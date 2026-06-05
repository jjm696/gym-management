<template>
  <div class="app-shell">
    <section v-if="!session.token" class="login-shell fitness-login">
      <div class="login-panel">
        <div class="login-copy">
          <p class="eyebrow">Fitness Club</p>
          <h1>健身俱乐部管理系统</h1>
          <p class="subtle">面向健身俱乐部日常运营、会员服务、课程预约、商品购买和内容管理的一体化平台。</p>
        </div>

        <div class="login-card">
          <form class="login-form" @submit.prevent="submitLogin">
            <label>
              <span>账号</span>
              <input v-model.trim="loginForm.username" placeholder="admin 或 member01" />
            </label>
            <label>
              <span>密码</span>
              <input v-model.trim="loginForm.password" type="password" placeholder="请输入密码" />
            </label>
            <button type="submit" :disabled="loading">{{ loading ? "登录中..." : "登录" }}</button>
          </form>
        </div>
      </div>

      <section v-if="message.text" class="feedback floating-feedback" :class="message.type">
        {{ message.text }}
      </section>
    </section>

    <section v-else class="workspace">
      <aside class="sidebar">
        <div class="user-chip">
          <div class="avatar-circle" @click="!isAdmin && (openAvatarPanel = !openAvatarPanel)">
            <img v-if="assetUrl(currentAvatar)" :src="assetUrl(currentAvatar)" alt="avatar" />
            <span v-else>{{ avatarFallback }}</span>
          </div>
          <div>
            <h2>{{ isAdmin ? "管理端" : "会员端" }}</h2>
            <p class="subtle">{{ session.realName || session.username }} / {{ roleLabel }}</p>
          </div>
        </div>

        <p class="subtle sidebar-hint">系统状态：{{ pingMessage }}</p>
        <p v-if="!isAdmin" class="subtle sidebar-hint">当前余额：¥{{ memberData.card?.balance ?? 0 }}</p>

        <div v-if="!isAdmin && openAvatarPanel" class="panel compact-panel">
          <div class="section-head">
            <h3>头像设置</h3>
            <button class="ghost" @click="openAvatarPanel = false">关闭</button>
          </div>
          <div class="upload-row">
            <input type="file" accept="image/png,image/jpeg,image/jpg,image/webp" @change="handleAvatarSelect" />
            <div v-if="avatarPreview" class="inline-preview avatar-preview">
              <img :src="avatarPreview" alt="avatar preview" />
            </div>
          </div>
        </div>

        <nav class="nav-list">
          <button
            v-for="item in navItems"
            :key="item.key"
            class="nav-item"
            :class="{ active: activeTab === item.key }"
            @click="changeTab(item.key)"
          >
            <span class="nav-icon" v-html="navSvg(item.key)"></span>
            <span class="nav-label">{{ item.label }}</span>
          </button>
        </nav>

        <button class="ghost" @click="logout">退出登录</button>
      </aside>

      <main class="content">
        <header class="topbar compact-topbar">
          <div class="topbar-title">
            <h1>{{ activeTitle }}</h1>
            <p class="subtle">{{ headerSubtitle }}</p>
          </div>
          <div class="topbar-actions">
            <input
              v-model.trim="searchKeyword"
              class="search-input"
              :placeholder="searchPlaceholder"
            />
            <button class="ghost" @click="loadData">刷新</button>
          </div>
        </header>

        <section v-if="message.text" class="feedback" :class="message.type">
          {{ message.text }}
        </section>

        <section v-if="isAdmin && activeTab === 'members'" class="stats-grid">
          <article v-for="item in adminStats" :key="item.label" class="stat-card">
            <div class="stat-head">
              <span class="stat-icon" v-html="statSvg(item.label)"></span>
              <span>{{ item.label }}</span>
            </div>
            <strong>{{ item.value }}</strong>
          </article>
        </section>

        <section v-if="isAdmin && activeTab === 'members'" class="panel tools-panel">
          <div class="section-head">
            <h3>维护工具</h3>
            <button class="ghost" @click="handlePasswordMigration">迁移用户密码为 BCrypt</button>
          </div>
        </section>

        <section v-if="!isAdmin && activeTab === 'profile'" class="member-layout">
          <article class="panel">
            <h3>个人资料</h3>
            <div class="detail-grid">
              <p><span>账号</span><strong>{{ memberData.profile?.username || "-" }}</strong></p>
              <p><span>姓名</span><strong>{{ memberData.profile?.realName || "-" }}</strong></p>
              <p><span>手机号</span><strong>{{ memberData.profile?.phone || "-" }}</strong></p>
              <p><span>角色</span><strong>{{ roleLabel }}</strong></p>
            </div>
          </article>

          <article class="panel">
            <h3>会员卡信息</h3>
            <div class="detail-grid">
              <p><span>卡号</span><strong>{{ memberData.card?.cardNo || "-" }}</strong></p>
              <p><span>卡种</span><strong>{{ memberData.card?.cardType || "-" }}</strong></p>
              <p><span>余额</span><strong>{{ memberData.card?.balance ?? "-" }}</strong></p>
              <p><span>状态</span><strong>{{ memberData.card?.status || "-" }}</strong></p>
              <p><span>到期时间</span><strong>{{ memberData.card?.expireDate || "-" }}</strong></p>
            </div>
          </article>

          <article class="panel">
            <h3>课程预约记录</h3>
            <ul class="mini-list">
              <li v-for="item in memberData.courseBookings" :key="item.id">
                {{ item.courseName }} / ¥{{ item.amount }} / {{ item.createdAt }}
              </li>
              <li v-if="memberData.courseBookings.length === 0">暂无课程预约记录</li>
            </ul>
          </article>

          <article class="panel">
            <h3>购买记录</h3>
            <ul class="mini-list">
              <li v-for="item in memberData.goodsOrders" :key="item.id">
                {{ item.goodsName }} x {{ item.quantity }} / ¥{{ item.amount }} / {{ item.createdAt }}
              </li>
              <li v-if="memberData.goodsOrders.length === 0">暂无商品购买记录</li>
            </ul>
          </article>

          <article class="panel">
            <h3>余额流水</h3>
            <ul class="mini-list">
              <li v-for="item in memberData.transactions" :key="item.id">
                {{ transactionTypeLabel(item.transactionType) }} / {{ businessTypeLabel(item.businessType) }} / ¥{{ item.amount }} / {{ item.balanceBefore }} → {{ item.balanceAfter }}
              </li>
              <li v-if="memberData.transactions.length === 0">暂无余额流水记录</li>
            </ul>
          </article>
        </section>

        <section v-if="activeTab === 'members'" class="panel">
          <div class="section-head">
            <h3>会员管理</h3>
            <div v-if="isAdmin" class="actions">
              <button class="ghost" @click="openCreate('users')">新增用户</button>
              <button class="ghost" @click="openCreate('memberCards')">新增会员卡</button>
            </div>
          </div>

          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr>
                  <th>用户ID</th>
                  <th>账号</th>
                  <th>姓名</th>
                  <th>手机号</th>
                  <th>角色</th>
                  <th>会员卡号</th>
                  <th>卡种</th>
                  <th>余额</th>
                  <th>状态</th>
                  <th>到期时间</th>
                  <th v-if="isAdmin">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in filteredMemberRows" :key="item.id">
                  <td>{{ item.id }}</td>
                  <td>{{ item.username }}</td>
                  <td>{{ item.realName }}</td>
                  <td>{{ item.phone }}</td>
                  <td>{{ item.role }}</td>
                  <td>{{ item.cardNo || "-" }}</td>
                  <td>{{ item.cardType || "-" }}</td>
                  <td>{{ item.balance ?? "-" }}</td>
                  <td>{{ item.status || "-" }}</td>
                  <td>{{ item.expireDate || "-" }}</td>
                  <td v-if="isAdmin" class="actions">
                    <button class="ghost" @click="openEdit('users', item)">编辑用户</button>
                    <button class="ghost" @click="openMemberCardForUser(item)">编辑会员卡</button>
                    <button class="ghost" :disabled="!item.cardId" @click="openRecharge(item)">充值</button>
                    <button class="danger" @click="removeItem('users', item.id)">删除用户</button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>

          <div v-if="isAdmin" class="panel compact-panel">
            <div class="section-head">
              <h3>余额流水</h3>
            </div>
            <div class="table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>用户</th>
                    <th>会员卡号</th>
                    <th>交易方向</th>
                    <th>业务类型</th>
                    <th>金额</th>
                    <th>变动前</th>
                    <th>变动后</th>
                    <th>时间</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="item in adminData.transactions" :key="item.id">
                    <td>{{ item.username || item.userId }}</td>
                    <td>{{ item.cardNo || "-" }}</td>
                    <td>{{ transactionTypeLabel(item.transactionType) }}</td>
                    <td>{{ businessTypeLabel(item.businessType) }}</td>
                    <td>{{ item.amount }}</td>
                    <td>{{ item.balanceBefore }}</td>
                    <td>{{ item.balanceAfter }}</td>
                    <td>{{ item.createdAt }}</td>
                  </tr>
                  <tr v-if="adminData.transactions.length === 0">
                    <td colspan="8">暂无流水记录</td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </section>

        <section v-if="activeTab === 'coaches'" class="panel">
          <div class="section-head">
            <h3>{{ isAdmin ? "教练管理" : "教练浏览" }}</h3>
            <div class="actions">
              <select v-model="coachSpecialtyFilter" class="select-input filter-select">
                <option value="">全部擅长方向</option>
                <option v-for="item in coachSpecialtyOptions" :key="item" :value="item">{{ item }}</option>
              </select>
              <button v-if="isAdmin" class="ghost" @click="openCreate('coaches')">新增教练</button>
            </div>
          </div>

          <div v-if="pageLoading" class="skeleton-grid">
            <div v-for="n in 8" :key="n" class="skeleton-card"></div>
          </div>
          <div v-else-if="filteredCoaches.length === 0" class="empty-state">暂无教练数据</div>
          <div v-else class="card-grid media-card-grid">
            <article
              v-for="item in filteredCoaches"
              :key="item.id"
              class="info-card preview-card coach-card"
              @click="!isAdmin && (selectedCoach = item)"
            >
              <div class="preview-box media-frame coach-preview">
                <img v-if="assetUrl(item.photoPath)" :src="assetUrl(item.photoPath)" :alt="item.name" />
                <div v-else class="empty-preview">暂无照片</div>
              </div>
              <strong>{{ item.name }}</strong>
              <p class="subtle">{{ item.phone }}</p>
              <p>{{ item.qualification || "暂无资质信息" }}</p>
              <p class="subtle">擅长：{{ item.specialty || "暂无擅长领域" }}</p>
              <p>{{ item.introduction || "暂无简介" }}</p>
              <div v-if="isAdmin" class="actions">
                <button class="ghost" @click.stop="openEdit('coaches', item)">编辑</button>
                <button class="danger" @click.stop="removeItem('coaches', item.id)">删除</button>
              </div>
            </article>
          </div>

          <article v-if="!isAdmin && selectedCoach" class="panel detail-panel">
            <div class="section-head">
              <h3>{{ selectedCoach.name }} 的详细信息</h3>
              <button class="ghost" @click="selectedCoach = null">收起</button>
            </div>
            <div class="detail-grid">
              <p><span>手机号</span><strong>{{ selectedCoach.phone || "-" }}</strong></p>
              <p><span>资质</span><strong>{{ selectedCoach.qualification || "-" }}</strong></p>
              <p><span>擅长领域</span><strong>{{ selectedCoach.specialty || "-" }}</strong></p>
            </div>
          </article>
        </section>

        <section v-if="activeTab === 'courses'" class="panel">
          <div class="section-head">
            <h3>{{ isAdmin ? "课程管理" : "课程预约" }}</h3>
            <div class="actions">
              <select v-model="courseCoachFilter" class="select-input filter-select">
                <option value="">全部教练</option>
                <option v-for="coach in courseCoachOptions" :key="coach.id" :value="coach.id">{{ coach.name }}</option>
              </select>
              <button v-if="isAdmin" class="ghost" @click="openCreate('courses')">新增课程</button>
            </div>
          </div>

          <div class="panel compact-panel">
            <div class="section-head">
              <h3>课程类型菜单</h3>
              <div v-if="isAdmin" class="actions">
                <button class="ghost" @click="openCreate('courseTypes')">新增类型</button>
                <button class="ghost" :disabled="!selectedCourseType" @click="editSelectedCourseType">编辑当前</button>
                <button class="danger" :disabled="!selectedCourseType" @click="deleteSelectedCourseType">删除当前</button>
              </div>
            </div>
            <div class="type-menu">
              <button class="type-pill" :class="{ active: !courseTypeFilter }" @click="courseTypeFilter = ''">全部类型</button>
              <button
                v-for="item in courseTypeOptions"
                :key="item"
                class="type-pill"
                :class="{ active: courseTypeFilter === item }"
                @click="courseTypeFilter = item"
              >
                {{ item }}
              </button>
            </div>
          </div>

          <div class="card-grid">
            <article v-for="item in filteredCourses" :key="item.id" class="info-card">
              <strong>{{ item.name }}</strong>
              <p class="subtle">{{ item.type }}</p>
              <p>教练：{{ item.coachName || `ID ${item.coachId}` }}</p>
              <p>{{ item.startTime }} 至 {{ item.endTime }}</p>
              <p class="subtle">教室：{{ item.classroom || "-" }} / 容量：{{ item.capacity || 0 }}</p>
              <p class="subtle">费用：¥{{ item.price ?? 39.9 }}</p>
              <p class="subtle">状态：{{ courseStatusLabel(item.status) }}</p>
              <div v-if="isAdmin" class="actions">
                <button class="ghost" @click="openEdit('courses', item)">编辑</button>
                <button class="ghost" @click="toggleCourseStatus(item)">
                  {{ (item.status || 'ACTIVE') === 'OFF_SHELF' ? '上架' : '下架' }}
                </button>
                <button class="danger" @click="removeItem('courses', item.id)">删除</button>
              </div>
              <div v-else class="actions">
                <button @click="handleBookCourseConfirm(item.id)">预约课程</button>
              </div>
            </article>
          </div>
        </section>

        <section v-if="activeTab === 'goods'" class="panel shopping-panel shopping-panel-v2">
          <div class="section-head shopping-head">
            <div>
              <h3>{{ isAdmin ? "商品管理" : "健身商城" }}</h3>
            </div>
            <button v-if="isAdmin" class="ghost" @click="openCreate('goods')">新增商品</button>
          </div>

          <div class="shopping-layout shopping-layout-v2">
            <div class="goods-list-column">
              <div class="card-grid goods-grid media-card-grid">
                <article v-for="item in filteredGoods" :key="item.id" class="info-card shopping-card shopping-card-v2">
                  <div class="preview-box media-frame shopping-preview">
                    <img v-if="primaryGoodsImage(item)" :src="assetUrl(primaryGoodsImage(item))" :alt="item.name" />
                    <div v-else class="empty-preview">暂无图片</div>
                  </div>
                  <div class="shopping-card-body">
                    <div class="shopping-card-head">
                      <strong>{{ item.name }}</strong>
                      <span class="goods-price">¥{{ item.price }}</span>
                    </div>
                    <p class="subtle">库存：{{ item.stock }}</p>
                    <p class="subtle">状态：{{ item.status || 'ACTIVE' }}</p>
                    <p>{{ item.description || "暂无描述" }}</p>
                  </div>
                  <div v-if="isAdmin" class="actions">
                    <button class="ghost" @click="openEdit('goods', item)">编辑</button>
                    <button class="ghost" @click="toggleGoodsStatus(item)">
                      {{ (item.status || 'ACTIVE') === 'OFF_SHELF' ? '上架' : '下架' }}
                    </button>
                    <button class="danger" @click="removeItem('goods', item.id)">删除</button>
                  </div>
                  <div v-else class="actions with-input shopping-actions">
                    <input v-model.number="buyQuantityMap[item.id]" type="number" min="1" placeholder="数量" />
                    <button class="ghost" @click="handleAddToCart(item.id)">加入购物车</button>
                    <button @click="handleBuyGoodsConfirm(item.id)">立即购买</button>
                  </div>
                </article>
              </div>
            </div>

            <aside v-if="!isAdmin" class="panel cart-panel cart-panel-v2">
              <div class="cart-shell">
                <div class="section-head cart-head">
                  <div class="cart-title-block">
                    <h3>购物车</h3>
                    <p class="subtle cart-caption">已选 {{ memberData.cartItems.length }} 件商品，可集中结算</p>
                  </div>
                  <button class="ghost" @click="loadData">刷新</button>
                </div>
                <div v-if="memberData.cartItems.length === 0" class="empty-state small-empty cart-empty-state">购物车为空</div>
                <ul v-else class="mini-list cart-list">
                  <li v-for="item in memberData.cartItems" :key="item.id" class="cart-row">
                    <div class="cart-item-copy">
                      <strong>{{ item.goodsName }}</strong>
                      <div class="subtle cart-price">¥{{ item.price }} x {{ item.quantity }}</div>
                    </div>
                    <button class="danger" @click="handleRemoveCartItem(item.goodsId)">移除</button>
                  </li>
                </ul>
                <div v-if="memberData.cartItems.length > 0" class="cart-summary">
                  <p class="cart-summary-clean"><span>合计</span><strong>¥{{ cartTotalAmount }}</strong></p>
                  <button class="cart-checkout-clean" @click="handleCheckoutCartConfirm">结算购物车</button>
                </div>
              </div>
            </aside>
          </div>
        </section>

        <section v-if="activeTab === 'wiki'" class="panel wiki-panel wiki-panel-v2">
          <div class="section-head wiki-head">
            <div>
              <h3>{{ isAdmin ? "健身百科管理" : "健身百科" }}</h3>
            </div>
            <button v-if="isAdmin" class="ghost" @click="openCreate('wiki')">新增文章</button>
          </div>

          <article v-if="selectedWiki" class="article-page">
            <div class="article-breadcrumb">
              <button class="ghost" @click="selectedWiki = null">返回百科列表</button>
              <span class="subtle">百科 / {{ selectedWiki.category || "未分类" }} / {{ selectedWiki.title }}</span>
            </div>
            <div class="article-detail-card article-page-card">
              <header class="article-detail-header">
                <span class="article-category">{{ selectedWiki.category || "未分类" }}</span>
                <h1>{{ selectedWiki.title }}</h1>
                <p class="article-lead">{{ summarizeText(selectedWiki.content, 120) }}</p>
              </header>
              <div class="article-detail-cover article-cover-wide">
                <img v-if="assetUrl(selectedWiki.coverPath)" :src="assetUrl(selectedWiki.coverPath)" :alt="selectedWiki.title" />
                <div v-else class="empty-preview">暂无封面</div>
              </div>
              <div class="article-detail-content article-content-prose">
                <h4>正文内容</h4>
                <p>{{ selectedWiki.content }}</p>
              </div>
              <div class="actions wiki-nav-actions">
                <button class="ghost" :disabled="!previousWiki" @click="selectedWiki = previousWiki">上一篇</button>
                <button class="ghost" :disabled="!nextWiki" @click="selectedWiki = nextWiki">下一篇</button>
              </div>
            </div>
          </article>

          <div v-else class="card-grid article-grid media-card-grid">
            <article v-for="item in filteredWiki" :key="item.id" class="info-card preview-card wiki-card" @click="selectedWiki = item">
              <div class="preview-box media-frame">
                <img v-if="assetUrl(item.coverPath)" :src="assetUrl(item.coverPath)" :alt="item.title" />
                <div v-else class="empty-preview">暂无封面</div>
              </div>
              <strong>{{ item.title }}</strong>
              <p class="subtle">{{ item.category }}</p>
              <p class="wiki-teaser">{{ summarizeText(item.content, 90) }}</p>
              <button v-if="!isAdmin" class="ghost article-link">查看详情</button>
              <div v-if="isAdmin" class="actions">
                <button class="ghost" @click.stop="openEdit('wiki', item)">编辑</button>
                <button class="danger" @click.stop="removeItem('wiki', item.id)">删除</button>
              </div>
            </article>
          </div>
        </section>

        <section v-if="formVisible" class="modal-mask" @click.self="closeForm">
          <div class="modal-card">
            <div class="section-head">
              <h3>{{ formMode === "create" ? "新增" : "编辑" }}{{ entityMap[editingKey].label }}</h3>
              <button class="ghost" @click="closeForm">关闭</button>
            </div>

            <form class="edit-form" @submit.prevent="submitForm">
              <label v-for="field in currentFields" :key="field.key">
                <span>{{ field.label }}</span>

                <select v-if="field.options" v-model="formState[field.key]" class="select-input">
                  <option value="">请选择</option>
                  <option v-for="option in field.options" :key="option.value || option" :value="option.value || option">
                    {{ option.label || option }}
                  </option>
                </select>

                <div v-else-if="editingKey === 'coaches' && field.key === 'photoPath'" class="upload-row">
                  <input v-model="formState[field.key]" type="text" placeholder="请选择或上传教练图片" />
                  <input type="file" accept="image/png,image/jpeg,image/jpg,image/webp" @change="handleFileSelect($event, field)" />
                </div>

                <div v-else-if="editingKey === 'goods' && field.key === 'imagePath'" class="upload-row">
                  <input v-model="formState[field.key]" type="text" placeholder="请选择或上传商品主图" />
                  <input type="file" accept="image/png,image/jpeg,image/jpg,image/webp" @change="handleFileSelect($event, field)" />
                </div>

                <div v-else-if="editingKey === 'wiki' && field.key === 'coverPath'" class="upload-row">
                  <input v-model="formState[field.key]" type="text" placeholder="请选择或上传百科封面" />
                  <input type="file" accept="image/png,image/jpeg,image/jpg,image/webp" @change="handleFileSelect($event, field)" />
                </div>

                <textarea v-else-if="field.type === 'textarea'" v-model="formState[field.key]" rows="4"></textarea>

                <input
                  v-else
                  v-model="formState[field.key]"
                  :type="field.type || 'text'"
                  :placeholder="field.placeholder || ''"
                  :readonly="editingKey === 'memberCards' && (field.key === 'userId' || field.key === 'cardNo')"
                />
              </label>

              <button type="submit">{{ formMode === "create" ? "确认新增" : "保存修改" }}</button>
            </form>
          </div>
        </section>

        <section v-if="rechargeVisible" class="modal-mask" @click.self="closeRecharge">
          <div class="modal-card">
            <div class="section-head">
              <h3>会员充值</h3>
              <button class="ghost" @click="closeRecharge">关闭</button>
            </div>

            <form class="edit-form" @submit.prevent="submitRecharge">
              <label>
                <span>会员账号</span>
                <input :value="rechargeTarget?.username || ''" readonly />
              </label>
              <label>
                <span>当前余额</span>
                <input :value="rechargeTarget?.balance ?? 0" readonly />
              </label>
              <label>
                <span>充值金额</span>
                <input v-model.number="rechargeForm.amount" type="number" min="0.01" step="0.01" placeholder="请输入充值金额" />
              </label>
              <label>
                <span>备注</span>
                <input v-model.trim="rechargeForm.remark" placeholder="例如：现场充值" />
              </label>

              <button type="submit">确认充值</button>
            </form>
          </div>
        </section>

        <section v-if="confirmState.visible" class="modal-mask" @click.self="closeConfirm(false)">
          <div class="modal-card confirm-card">
            <div class="section-head">
              <h3>{{ confirmState.title }}</h3>
            </div>
            <p class="subtle">{{ confirmState.message }}</p>
            <div class="actions confirm-actions">
              <button class="ghost" @click="closeConfirm(false)">取消</button>
              <button @click="closeConfirm(true)">确认</button>
            </div>
          </div>
        </section>
      </main>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import {
  addToCart,
  assetUrl,
  bookCourse,
  buyGoods,
  checkoutCart,
  clearAuth,
  createResource,
  deleteResource,
  fetchAdminDashboard,
  fetchMemberDashboard,
  fetchSecurePing,
  login,
  migratePasswords,
  rechargeMemberCard,
  removeCartItem,
  setAuthToken,
  updateCourseStatus,
  updateResource,
  uploadFile
} from './api'

const COURSE_TYPES = ['有氧', '力量', '瑜伽', '普拉提', '团课', '康复']
const COURSE_CLASSROOMS = ['A101', 'A102', 'B201', 'B202', 'C301', '瑜伽室', '力量训练区', '团课教室']
const COURSE_NAME_TYPE_MAP = {
  '有氧燃脂课': '有氧',
  '力量训练课': '力量',
  '瑜伽塑形课': '瑜伽',
  '普拉提核心课': '普拉提',
  '团课燃脂班': '团课',
  '康复拉伸课': '康复'
}

const entityMap = {
  users: {
    label: '用户',
    path: '/users',
    fields: [
      { key: 'username', label: '账号' },
      { key: 'password', label: '密码', type: 'password' },
      { key: 'realName', label: '姓名' },
      { key: 'phone', label: '手机号' },
      { key: 'role', label: '角色', options: ['ADMIN', 'MEMBER'] }
    ]
  },
  memberCards: {
    label: '会员卡',
    path: '/member-cards',
    fields: [
      { key: 'userId', label: '用户', options: [] },
      { key: 'cardNo', label: '卡号' },
      { key: 'cardType', label: '卡种', options: ['年卡', '季卡', '月卡'] },
      { key: 'balance', label: '余额', type: 'number' },
      { key: 'expireDate', label: '到期日期' },
      { key: 'status', label: '状态', options: ['ACTIVE', 'EXPIRED', 'DISABLED'] }
    ]
  },
  coaches: {
    label: '教练',
    path: '/coaches',
    fields: [
      { key: 'name', label: '姓名' },
      { key: 'phone', label: '手机号' },
      { key: 'qualification', label: '资质' },
      { key: 'specialty', label: '擅长领域' },
      { key: 'photoPath', label: '图片路径', module: 'coach' },
      { key: 'introduction', label: '简介', type: 'textarea' }
    ]
  },
  courses: {
    label: '课程',
    path: '/courses',
    fields: [
      { key: 'name', label: '课程名', options: Object.keys(COURSE_NAME_TYPE_MAP) },
      { key: 'type', label: '类型', options: [] },
      { key: 'startTime', label: '开始时间' },
      { key: 'endTime', label: '结束时间' },
      { key: 'coachId', label: '教练', type: 'number' },
      { key: 'price', label: '费用', type: 'number' },
      { key: 'capacity', label: '容量', type: 'number' },
      { key: 'classroom', label: '教室', options: COURSE_CLASSROOMS }
    ]
  },
  courseTypes: {
    label: '课程类型',
    path: '/course-types',
    fields: [
      { key: 'name', label: '类型名称' }
    ]
  },
  goods: {
    label: '商品',
    path: '/goods',
    fields: [
      { key: 'name', label: '名称' },
      { key: 'price', label: '价格', type: 'number' },
      { key: 'stock', label: '库存', type: 'number' },
      { key: 'imagePath', label: '主图路径', module: 'goods' },
      { key: 'imagePaths', label: '附加图片路径' },
      { key: 'description', label: '描述', type: 'textarea' }
    ]
  },
  wiki: {
    label: '百科',
    path: '/wiki',
    fields: [
      { key: 'title', label: '标题' },
      { key: 'category', label: '分类' },
      { key: 'coverPath', label: '封面路径', module: 'wiki' },
      { key: 'content', label: '内容', type: 'textarea' }
    ]
  }
}

const session = reactive({ token: '', userId: null, username: '', realName: '', role: '' })
const loginForm = reactive({ username: 'admin', password: '123456' })
const adminData = reactive({ users: [], memberCards: [], transactions: [], coaches: [], courseTypes: [], courses: [], goods: [], wiki: [] })
const memberData = reactive({ profile: null, card: null, transactions: [], coaches: [], courseTypes: [], courses: [], goods: [], wiki: [], courseBookings: [], goodsOrders: [], cartItems: [] })
const message = reactive({ text: '', type: 'success' })
const confirmState = reactive({ visible: false, title: '操作确认', message: '', resolver: null })

const loading = ref(false)
const pageLoading = ref(false)
const activeTab = ref('members')
const searchKeyword = ref('')
const pingMessage = ref('未登录')
const coachSpecialtyFilter = ref('')
const courseTypeFilter = ref('')
const courseCoachFilter = ref('')
const buyQuantityMap = reactive({})
const selectedGoodsImageMap = reactive({})
const selectedCoach = ref(null)
const selectedWiki = ref(null)
const rechargeVisible = ref(false)
const rechargeTarget = ref(null)
const rechargeForm = reactive({ amount: '', remark: '' })
const openAvatarPanel = ref(false)
const avatarPreview = ref('')
const formVisible = ref(false)
const formMode = ref('create')
const editingKey = ref('users')
const editingId = ref(null)
const formState = reactive({})

const isAdmin = computed(() => session.role === 'ADMIN')
const roleLabel = computed(() => (isAdmin.value ? '管理员' : '普通会员'))
const currentAvatar = computed(() => memberData.profile?.avatarUrl || '')
const avatarFallback = computed(() => (memberData.profile?.realName || memberData.profile?.username || '?').slice(0, 1))
const activeTitle = computed(() => navItems.value.find((item) => item.key === activeTab.value)?.label || '工作台')
const headerSubtitle = computed(() => (
  isAdmin.value
    ? '管理会员、教练、课程、商品和百科内容。'
    : '查看资料、预约课程、选购商品并浏览健身百科。'
))
const navItems = computed(() => (
  isAdmin.value
    ? [
        { key: 'members', label: '会员管理' },
        { key: 'coaches', label: '教练' },
        { key: 'courses', label: '课程' },
        { key: 'goods', label: '商品' },
        { key: 'wiki', label: '百科' }
      ]
    : [
        { key: 'profile', label: '个人中心' },
        { key: 'coaches', label: '教练' },
        { key: 'courses', label: '课程' },
        { key: 'goods', label: '商品' },
        { key: 'wiki', label: '百科' }
      ]
))
const adminStats = computed(() => [
  { label: '用户', value: adminData.users.length },
  { label: '会员卡', value: adminData.memberCards.length },
  { label: '课程', value: adminData.courses.length },
  { label: '教练', value: adminData.coaches.length }
])
const searchPlaceholder = computed(() => {
  const map = {
    members: '搜索账号、姓名、手机号',
    profile: '搜索个人信息',
    coaches: '搜索姓名、资质、擅长领域',
    courses: '搜索课程名、教练、教室',
    goods: '搜索商品名、描述',
    wiki: '搜索标题、分类、内容'
  }
  return map[activeTab.value] || '搜索'
})
const currentFields = computed(() => {
  if (editingKey.value === 'memberCards') {
    const usersWithCard = new Set(adminData.memberCards.map((card) => Number(card.userId)))
    return entityMap.memberCards.fields.map((field) => {
      if (field.key !== 'userId') return field
      return {
        ...field,
        options: adminData.users
          .filter((user) => !usersWithCard.has(Number(user.id)) || Number(user.id) === Number(formState.userId))
          .map((user) => ({ value: user.id, label: `${user.id} / ${user.username} / ${user.realName || '未填写姓名'}` }))
      }
    })
  }
  if (editingKey.value === 'courses') {
    return entityMap.courses.fields.map((field) => {
      if (field.key === 'type') {
        const options = [...courseTypeOptions.value]
        if (formState.type && !options.includes(formState.type)) {
          options.unshift(formState.type)
        }
        return { ...field, options }
      }
      if (field.key === 'name') {
        const options = [...Object.keys(COURSE_NAME_TYPE_MAP)]
        if (formState.name && !options.includes(formState.name)) {
          options.unshift(formState.name)
        }
        return { ...field, options }
      }
      if (field.key === 'coachId') {
        const options = adminData.coaches.map((coach) => ({ value: coach.id, label: `${coach.name} / ${coach.specialty || '未填写擅长方向'}` }))
        if (formState.coachId && !options.some((option) => Number(option.value) === Number(formState.coachId))) {
          options.unshift({ value: formState.coachId, label: `ID ${formState.coachId}` })
        }
        return {
          ...field,
          type: undefined,
          options
        }
      }
      if (field.key === 'startTime' || field.key === 'endTime') {
        const options = [...courseTimeOptions.value]
        if (formState[field.key] && !options.some((option) => option.value === formState[field.key])) {
          options.unshift({ value: formState[field.key], label: String(formState[field.key]).replace('T', ' ') })
        }
        return { ...field, options }
      }
      if (field.key === 'classroom') {
        const options = [...COURSE_CLASSROOMS]
        if (formState.classroom && !options.includes(formState.classroom)) {
          options.unshift(formState.classroom)
        }
        return { ...field, options }
      }
      return field
    })
  }
  return entityMap[editingKey.value]?.fields || []
})
const mergedMemberRows = computed(() => {
  const cardsByUserId = new Map(adminData.memberCards.map((card) => [card.userId, card]))
  return filterRows(
    adminData.users.map((user) => ({
      ...user,
      cardId: (cardsByUserId.get(user.id) || {}).id || null,
      ...(cardsByUserId.get(user.id) || {})
    })),
    ['username', 'realName', 'phone', 'role', 'cardNo', 'cardType']
  )
})
const filteredMemberRows = computed(() => mergedMemberRows.value)
const coachSpecialtyOptions = computed(() => Array.from(new Set((isAdmin.value ? adminData.coaches : memberData.coaches).map((item) => item.specialty).filter(Boolean))))
const courseTypeOptions = computed(() => {
  const names = (isAdmin.value ? adminData.courseTypes : memberData.courseTypes).map((item) => item.name).filter(Boolean)
  return names.length > 0 ? names : COURSE_TYPES
})
const selectedCourseType = computed(() => adminData.courseTypes.find((item) => item.name === courseTypeFilter.value) || null)
const courseTimeOptions = computed(() => buildCourseTimeOptions())
const filteredCoaches = computed(() => filterRows(isAdmin.value ? adminData.coaches : memberData.coaches, ['name', 'qualification', 'specialty', 'introduction']).filter((item) => !coachSpecialtyFilter.value || item.specialty === coachSpecialtyFilter.value))
const courseCoachOptions = computed(() => (isAdmin.value ? adminData.coaches : memberData.coaches).map((item) => ({ id: item.id, name: item.name })))
const filteredCourses = computed(() => {
  const list = filterRows(isAdmin.value ? adminData.courses : memberData.courses, ['name', 'type', 'coachName', 'classroom'])
    .filter((item) => (!courseTypeFilter.value || item.type === courseTypeFilter.value) && (!courseCoachFilter.value || Number(item.coachId) === Number(courseCoachFilter.value)))
  return [...list].sort(compareCourseRecords)
})
const filteredGoods = computed(() => filterRows(isAdmin.value ? adminData.goods : memberData.goods, ['name', 'description']))
const filteredWiki = computed(() => filterRows(isAdmin.value ? adminData.wiki : memberData.wiki, ['title', 'category', 'content']))
const cartTotalAmount = computed(() => (memberData.cartItems || []).reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 0), 0).toFixed(2))
const selectedWikiIndex = computed(() => memberData.wiki.findIndex((item) => Number(item.id) === Number(selectedWiki.value?.id)))
const previousWiki = computed(() => (selectedWikiIndex.value > 0 ? memberData.wiki[selectedWikiIndex.value - 1] : null))
const nextWiki = computed(() => (selectedWikiIndex.value >= 0 && selectedWikiIndex.value < memberData.wiki.length - 1 ? memberData.wiki[selectedWikiIndex.value + 1] : null))

watch(
  () => formState.name,
  (name) => {
    if (editingKey.value !== 'courses' || formMode.value !== 'create') return
    if (!name) return
    if (COURSE_NAME_TYPE_MAP[name]) {
      formState.type = COURSE_NAME_TYPE_MAP[name]
    }
  }
)

function buildCourseTimeOptions() {
  const options = []
  const today = new Date()
  for (let dayOffset = 0; dayOffset < 14; dayOffset += 1) {
    for (let hour = 8; hour <= 21; hour += 1) {
      const date = new Date(today.getFullYear(), today.getMonth(), today.getDate() + dayOffset, hour, 0, 0)
      const value = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}T${String(date.getHours()).padStart(2, '0')}:00:00`
      const label = `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, '0')}:00`
      options.push({ value, label })
    }
  }
  return options
}

function compareCourseRecords(a, b) {
  const rankA = a.status === 'ACTIVE' || !a.status ? 0 : 1
  const rankB = b.status === 'ACTIVE' || !b.status ? 0 : 1
  if (rankA !== rankB) return rankA - rankB
  const timeA = new Date(a.startTime || 0).getTime()
  const timeB = new Date(b.startTime || 0).getTime()
  if (timeA !== timeB) return timeB - timeA
  return Number(b.id || 0) - Number(a.id || 0)
}

function filterRows(list, fields) {
  if (!searchKeyword.value) return list
  const keyword = searchKeyword.value.toLowerCase()
  return list.filter((item) => fields.some((field) => String(item[field] || '').toLowerCase().includes(keyword)))
}

function transactionTypeLabel(value) {
  const map = {
    RECHARGE: '充值',
    CONSUME: '消费'
  }
  return map[value] || value || '-'
}

function businessTypeLabel(value) {
  const map = {
    MANUAL_RECHARGE: '手动充值',
    COURSE_BOOKING: '课程预约',
    GOODS_PURCHASE: '商品购买',
    CART_CHECKOUT: '购物车结算',
    UNKNOWN: '未知'
  }
  return map[value] || value || '-'
}

function courseStatusLabel(value) {
  const map = {
    ACTIVE: '上架',
    OFF_SHELF: '下架'
  }
  return map[value] || value || '-'
}

function goodsImages(item) {
  const list = []
  if (item.imagePath) list.push(item.imagePath)
  if (item.imagePaths) {
    String(item.imagePaths)
      .split(',')
      .map((s) => s.trim())
      .filter(Boolean)
      .forEach((s) => {
        if (!list.includes(s)) list.push(s)
      })
  }
  return list
}

function primaryGoodsImage(item) {
  return selectedGoodsImageMap[item.id] || goodsImages(item)[0] || ''
}

function nextAvailableNumber(values) {
  const used = new Set(values.map((value) => Number(value)).filter((value) => Number.isInteger(value) && value > 0))
  let candidate = 1
  while (used.has(candidate)) candidate += 1
  return candidate
}

function suggestNextCardNo() {
  const prefix = `CARD${new Date().toISOString().slice(0, 10).replace(/-/g, '')}`
  const usedNumbers = adminData.memberCards
    .map((card) => String(card.cardNo || ''))
    .filter((cardNo) => cardNo.startsWith(prefix))
    .map((cardNo) => {
      const match = cardNo.match(/(\d+)$/)
      return match ? Number(match[1]) : null
    })
    .filter((value) => Number.isInteger(value) && value > 0)
  return `${prefix}${String(nextAvailableNumber(usedNumbers)).padStart(4, '0')}`
}

function suggestMemberCardUserId() {
  const usersWithCard = new Set(adminData.memberCards.map((card) => Number(card.userId)))
  const userWithoutCard = adminData.users
    .map((user) => Number(user.id))
    .filter((id) => Number.isInteger(id) && id > 0 && !usersWithCard.has(id))
    .sort((a, b) => a - b)[0]
  return userWithoutCard || ''
}

function showMessage(text, type = 'success') {
  message.text = text
  message.type = type
  clearTimeout(showMessage.timer)
  showMessage.timer = setTimeout(() => {
    message.text = ''
  }, 2600)
}

function applySession(payload) {
  session.token = payload.token || ''
  session.userId = payload.userId || null
  session.username = payload.username || ''
  session.realName = payload.realName || ''
  session.role = payload.role || ''
}

function summarizeText(text, length = 80) {
  const normalized = String(text || '').replace(/\s+/g, ' ').trim()
  if (!normalized) return '暂无内容'
  return normalized.length > length ? `${normalized.slice(0, length)}...` : normalized
}

function changeTab(tab) {
  activeTab.value = tab
  searchKeyword.value = ''
  selectedCoach.value = null
  selectedWiki.value = null
}

function openCreate(key) {
  editingKey.value = key
  editingId.value = null
  formMode.value = 'create'
  Object.keys(formState).forEach((k) => delete formState[k])
  currentFields.value.forEach((field) => { formState[field.key] = '' })
  if (key === 'courses') {
    formState.startTime = courseTimeOptions.value[0]?.value || ''
    formState.endTime = courseTimeOptions.value[1]?.value || ''
    formState.classroom = COURSE_CLASSROOMS[0]
  }
  if (key === 'memberCards') {
    formState.userId = suggestMemberCardUserId()
    formState.cardNo = suggestNextCardNo()
    formState.cardType = '年卡'
    formState.balance = 0
    formState.status = 'ACTIVE'
  }
  formVisible.value = true
}

function openEdit(key, item) {
  editingKey.value = key
  editingId.value = item.id
  formMode.value = 'edit'
  Object.keys(formState).forEach((k) => delete formState[k])
  currentFields.value.forEach((field) => { formState[field.key] = item[field.key] ?? '' })
  formVisible.value = true
}

function openMemberCardForUser(item) {
  if (item.cardId) {
    openEdit('memberCards', {
      id: item.cardId,
      userId: item.id,
      cardNo: item.cardNo,
      cardType: item.cardType,
      balance: item.balance,
      status: item.status,
      expireDate: item.expireDate
    })
    return
  }
  openCreate('memberCards')
  formState.userId = item.id
}

function openRecharge(item) {
  if (!item.cardId) {
    showMessage('请先为该会员新增会员卡', 'error')
    return
  }
  rechargeTarget.value = item
  rechargeForm.amount = ''
  rechargeForm.remark = ''
  rechargeVisible.value = true
}

function closeRecharge() {
  rechargeVisible.value = false
  rechargeTarget.value = null
  rechargeForm.amount = ''
  rechargeForm.remark = ''
}

function closeForm() {
  formVisible.value = false
}

function closeConfirm(result) {
  if (typeof confirmState.resolver === 'function') {
    confirmState.resolver(result)
  }
  confirmState.visible = false
  confirmState.title = '操作确认'
  confirmState.message = ''
  confirmState.resolver = null
}

function openConfirm(title, message) {
  confirmState.title = title
  confirmState.message = message
  confirmState.visible = true
  return new Promise((resolve) => {
    confirmState.resolver = resolve
  })
}

async function loadData(options = {}) {
  if (!options.silent) pageLoading.value = true
  try {
    const ping = await fetchSecurePing()
    pingMessage.value = ping.data
    if (isAdmin.value) {
      Object.assign(adminData, await fetchAdminDashboard({ size: 8 }))
    } else {
      Object.assign(memberData, await fetchMemberDashboard({ size: 8 }))
    }
  } catch (error) {
    showMessage(error.response?.data?.message || '数据加载失败', 'error')
  } finally {
    if (!options.silent) pageLoading.value = false
  }
}

async function submitLogin() {
  loading.value = true
  try {
    const payload = await login(loginForm)
    clearAuth()
    setAuthToken(payload.token)
    applySession(payload)
    activeTab.value = isAdmin.value ? 'members' : 'profile'
    await loadData()
    showMessage('登录成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '用户名或密码错误', 'error')
  } finally {
    loading.value = false
  }
}

function logout() {
  clearAuth()
  applySession({})
  activeTab.value = 'members'
  pingMessage.value = '未登录'
  searchKeyword.value = ''
  selectedCoach.value = null
  selectedWiki.value = null
}

async function submitForm() {
  const key = editingKey.value
  const payload = {}
  currentFields.value.forEach((field) => {
    let value = formState[field.key]
    if (value === '') return
    if (field.type === 'number') value = Number(value)
    payload[field.key] = value
  })
  try {
    if (formMode.value === 'create') {
      await createResource(entityMap[key].path, payload)
      showMessage(`${entityMap[key].label}新增成功`)
    } else {
      await updateResource(entityMap[key].path, editingId.value, payload)
      showMessage(`${entityMap[key].label}更新成功`)
    }
    closeForm()
    await loadData({ silent: true })
  } catch (error) {
    const errorMessage = error.response?.data?.message || '提交失败'
    if (key === 'courses' && /课程安排|排课冲突|冲突/.test(errorMessage)) {
      closeForm()
    }
    showMessage(errorMessage, 'error')
  }
}

async function submitRecharge() {
  if (!rechargeTarget.value?.cardId) {
    showMessage('会员卡不存在，无法充值', 'error')
    return
  }
  const amount = Number(rechargeForm.amount)
  if (!amount || amount <= 0) {
    showMessage('请输入有效的充值金额', 'error')
    return
  }
  try {
    await rechargeMemberCard(rechargeTarget.value.cardId, {
      amount,
      remark: rechargeForm.remark || ''
    })
    showMessage('充值成功')
    closeRecharge()
    await loadData({ silent: true })
  } catch (error) {
    showMessage(error.response?.data?.message || '充值失败', 'error')
  }
}

async function removeItem(key, id) {
  try {
    const confirmed = await openConfirm(
      '删除确认',
      `确认删除${entityMap[key].label}吗？删除后将无法恢复。`
    )
    if (!confirmed) return
    await deleteResource(entityMap[key].path, id)
    await loadData({ silent: true })
    showMessage(`${entityMap[key].label}删除成功`)
  } catch (error) {
    showMessage(error.response?.data?.message || '删除失败', 'error')
  }
}

function editSelectedCourseType() {
  if (!selectedCourseType.value) return
  openEdit('courseTypes', selectedCourseType.value)
}

async function deleteSelectedCourseType() {
  if (!selectedCourseType.value) return
  await removeItem('courseTypes', selectedCourseType.value.id)
}

async function toggleCourseStatus(item) {
  const currentStatus = item.status || 'ACTIVE'
  const nextStatus = currentStatus === 'OFF_SHELF' ? 'ACTIVE' : 'OFF_SHELF'
  try {
    await updateCourseStatus(item.id, nextStatus)
    await loadData({ silent: true })
    showMessage(`课程${nextStatus === 'ACTIVE' ? '上架' : '下架'}成功`)
  } catch (error) {
    showMessage(error.response?.data?.message || '课程状态更新失败', 'error')
  }
}

async function handleBookCourseConfirm(courseId) {
  const course = memberData.courses.find((item) => Number(item.id) === Number(courseId))
  const amount = Number(course?.price ?? 0)
  const confirmed = await openConfirm(
    '预约确认',
    `确认预约课程“${course?.name || '未命名课程'}”吗？本次将扣除余额 ${amount.toFixed(2)} 元。`
  )
  if (!confirmed) return
  return handleBookCourse(courseId)
}

async function handleBookCourse(courseId) {
  try {
    await bookCourse(courseId)
    await loadData({ silent: true })
    showMessage('预约课程成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '预约课程失败', 'error')
  }
}

async function handleAddToCart(goodsId) {
  const quantity = Number(buyQuantityMap[goodsId] || 1)
  if (!quantity || quantity <= 0) {
    showMessage('请输入有效的加入数量', 'error')
    return
  }
  try {
    await addToCart(goodsId, quantity)
    await loadData({ silent: true })
    showMessage('加入购物车成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '加入购物车失败', 'error')
  }
}

async function handleRemoveCartItem(goodsId) {
  try {
    await removeCartItem(goodsId)
    await loadData({ silent: true })
    showMessage('移除购物车商品成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '移除失败', 'error')
  }
}

async function handleBuyGoodsConfirm(goodsId) {
  const quantity = Number(buyQuantityMap[goodsId] || 1)
  if (!quantity || quantity <= 0) {
    showMessage('请输入有效的购买数量', 'error')
    return
  }
  const goods = memberData.goods.find((item) => Number(item.id) === Number(goodsId))
  const totalAmount = Number(goods?.price || 0) * quantity
  const confirmed = await openConfirm(
    '购买确认',
    `确认购买商品“${goods?.name || '未命名商品'}”${quantity} 件吗？本次将扣除余额 ${totalAmount.toFixed(2)} 元。`
  )
  if (!confirmed) return
  return handleBuyGoods(goodsId)
}

async function handleBuyGoods(goodsId) {
  const quantity = Number(buyQuantityMap[goodsId] || 1)
  if (!quantity || quantity <= 0) {
    showMessage('请输入有效的购买数量', 'error')
    return
  }
  try {
    await buyGoods(goodsId, quantity)
    await loadData({ silent: true })
    showMessage('商品购买成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '商品购买失败', 'error')
  }
}

async function toggleGoodsStatus(item) {
  const currentStatus = item.status || 'ACTIVE'
  const nextStatus = currentStatus === 'OFF_SHELF' ? 'ACTIVE' : 'OFF_SHELF'
  try {
    await updateResource('/goods', item.id, {
      name: item.name,
      price: item.price,
      stock: item.stock,
      imagePath: item.imagePath,
      imagePaths: item.imagePaths,
      description: item.description,
      status: nextStatus
    })
    await loadData({ silent: true })
    showMessage(`商品${nextStatus === 'ACTIVE' ? '上架' : '下架'}成功`)
  } catch (error) {
    showMessage(error.response?.data?.message || '商品状态更新失败', 'error')
  }
}

async function handleCheckoutCart() {
  try {
    await checkoutCart()
    await loadData({ silent: true })
    showMessage('购物车结算成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '购物车结算失败', 'error')
  }
}

async function handleCheckoutCartConfirm() {
  const totalAmount = Number(cartTotalAmount.value || 0)
  const confirmed = await openConfirm(
    '结算确认',
    `确认结算购物车中的 ${memberData.cartItems.length} 件商品吗？本次将扣除余额 ${totalAmount.toFixed(2)} 元。`
  )
  if (!confirmed) return
  return handleCheckoutCart()
}

async function handleAvatarSelect(event) {
  const file = event.target.files?.[0]
  if (!file || !memberData.profile?.id) return
  try {
    const result = await uploadFile(file, 'avatar')
    avatarPreview.value = assetUrl(result.url)
    await updateResource('/users', memberData.profile.id, { ...memberData.profile, avatarUrl: result.url })
    await loadData({ silent: true })
    showMessage('头像更新成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '头像上传失败', 'error')
  } finally {
    event.target.value = ''
  }
}

async function handlePasswordMigration() {
  try {
    const result = await migratePasswords()
    showMessage(`迁移完成，共处理 ${result.total} 个用户，升级 ${result.upgraded} 个密码`)
  } catch (error) {
    showMessage(error.response?.data?.message || '密码迁移失败', 'error')
  }
}

async function handleFileSelect(event, field) {
  const file = event.target.files?.[0]
  if (!file) return
  try {
    const result = await uploadFile(file, field.module || 'common')
    formState[field.key] = result.url
    showMessage('文件上传成功')
  } catch (error) {
    showMessage(error.response?.data?.message || '文件上传失败', 'error')
  } finally {
    event.target.value = ''
  }
}

function navSvg(key) {
  const map = {
    members: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="8" r="3"/><path d="M5 19c1.6-2.8 4-4.2 7-4.2s5.4 1.4 7 4.2"/></svg>',
    profile: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="8" r="3.2"/><path d="M5 19c1.6-2.8 4-4.2 7-4.2s5.4 1.4 7 4.2"/></svg>',
    coaches: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="7" r="3"/><path d="M7 21v-4l5-3 5 3v4"/></svg>',
    courses: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="4" y="5" width="16" height="14" rx="2"/><path d="M8 3v4"/><path d="M16 3v4"/><path d="M4 10h16"/></svg>',
    goods: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M6 7h15l-1.5 8.5H8z"/><path d="M6 7 5 4H3"/><circle cx="9" cy="19" r="1.2"/><circle cx="18" cy="19" r="1.2"/></svg>',
    wiki: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M6 4h10l3 3v13H6z"/><path d="M16 4v4h4"/><path d="M9 12h6"/><path d="M9 16h6"/></svg>'
  }
  return map[key] || map.members
}

function statSvg(label) {
  if (label === '用户') return navSvg('members')
  if (label === '会员卡') return navSvg('profile')
  if (label === '课程') return navSvg('courses')
  return navSvg('coaches')
}

onMounted(() => {
  clearAuth()
})
</script>
