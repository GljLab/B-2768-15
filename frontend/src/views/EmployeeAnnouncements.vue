<template>
  <div class="announcements-container">
    <div v-if="urgentAnnouncements.length > 0" class="urgent-banner">
      <div class="urgent-content">
        <WarningOutlined class="urgent-icon" />
        <div class="urgent-list">
          <div
            v-for="item in urgentAnnouncements"
            :key="item.id"
            class="urgent-item"
            @click="viewDetail(item)"
          >
            <span class="urgent-tag">{{ item.importance === 4 ? '特急' : '紧急' }}</span>
            <span class="urgent-title">{{ item.title }}</span>
          </div>
        </div>
      </div>
    </div>

    <div class="top-bar">
      <div class="top-bar-left">
        <BellOutlined class="notification-bell" @click="toggleMessagePanel" />
        <span v-if="systemUnreadCount > 0" class="notification-badge">{{ systemUnreadCount > 99 ? '99+' : systemUnreadCount }}</span>
      </div>
      <div v-if="messagePanelVisible" class="message-panel">
        <div class="message-panel-header">
          <span>系统消息</span>
          <a-button type="link" size="small" @click="handleMarkAllMessagesRead">全部已读</a-button>
        </div>
        <div class="message-panel-body">
          <div v-if="systemMessages.length === 0" class="message-empty">暂无消息</div>
          <div
            v-for="msg in systemMessages"
            :key="msg.id"
            class="message-item"
            :class="{ unread: !msg.isRead }"
            @click="handleMessageClick(msg)"
          >
            <div class="message-item-dot" v-if="!msg.isRead"></div>
            <div class="message-item-content">
              <div class="message-item-title">{{ msg.title }}</div>
              <div class="message-item-time">{{ formatDateTime(msg.createdAt) }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="pendingList.length > 0 && activeTab === 'active'" class="pending-section">
      <div class="section-title">
        <ClockCircleOutlined /> 待处理信息
      </div>
      <div class="pending-cards">
        <div
          v-for="item in pendingList"
          :key="'pending-' + item.id"
          class="pending-card"
          :class="getPriorityClass(item.priority)"
          @click="viewDetail(item)"
        >
          <div class="pending-card-header">
            <a-tag :color="getPriorityColor(item.importance)">{{ getPriorityText(item.priority) }}</a-tag>
            <span class="pending-countdown" v-if="item.endDate">
              <FieldTimeOutlined /> {{ getCountdown(item.endDate) }}
            </span>
          </div>
          <div class="pending-card-title">{{ item.title }}</div>
          <div class="pending-card-meta">
            <span>{{ item.publisherName }}</span>
            <span v-if="item.forceConfirm === 1" class="force-confirm-label">需确认</span>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="filter-section">
        <div class="filter-row">
          <a-select v-model:value="filterCategory" placeholder="选择类别" style="width: 160px" allow-clear @change="handleFilter">
            <a-select-option value="all">全部类别</a-select-option>
            <a-select-option v-for="cat in categories" :key="cat.id" :value="cat.id">
              {{ cat.categoryName }}
            </a-select-option>
          </a-select>

          <a-select v-model:value="filterPriority" placeholder="重要程度" style="width: 140px" allow-clear @change="handleFilter">
            <a-select-option value="all">全部程度</a-select-option>
            <a-select-option value="normal">常规</a-select-option>
            <a-select-option value="attention">关注</a-select-option>
            <a-select-option value="urgent">紧急</a-select-option>
            <a-select-option value="superurgent">特急</a-select-option>
          </a-select>

          <a-select v-model:value="filterReadStatus" placeholder="阅览状态" style="width: 140px" allow-clear @change="handleFilter">
            <a-select-option value="all">全部状态</a-select-option>
            <a-select-option value="unread">未阅</a-select-option>
            <a-select-option value="read">已阅</a-select-option>
          </a-select>

          <a-select v-model:value="activeTab" style="width: 140px" @change="handleTabChange">
            <a-select-option value="active">当前信息</a-select-option>
            <a-select-option value="archived">过期归档</a-select-option>
          </a-select>

          <a-input-search
            v-model:value="searchKeyword"
            placeholder="搜索关键词"
            style="width: 240px"
            @search="handleSearch"
            enter-button
            allow-clear
          />
          <a-button v-if="unreadCount > 0" type="link" @click="handleClearAllUnread">
            全部已阅
          </a-button>
        </div>
      </div>

      <div v-if="pinnedAnnouncements.length > 0 && activeTab === 'active'" class="pinned-section">
        <div class="section-title">
          <PushpinOutlined /> 置顶信息
        </div>
        <div
          v-for="item in pinnedAnnouncements"
          :key="'pinned-' + item.id"
          class="announcement-card pinned"
          :class="getPriorityClass(item.priority)"
          @click="viewDetail(item)"
        >
          <div class="card-left">
            <a-badge v-if="!item.isRead" color="red" :offset="[2, 2]">
              <div class="priority-badge" :class="'badge-' + item.priority">
                {{ getPriorityText(item.priority) }}
              </div>
            </a-badge>
            <a-badge v-else>
              <div class="priority-badge" :class="'badge-' + item.priority">
                {{ getPriorityText(item.priority) }}
              </div>
            </a-badge>
            <PushpinOutlined class="pinned-icon" />
          </div>
          <div class="card-content">
            <div class="card-header">
              <h3 class="card-title" v-html="highlightKeyword(item.title)"></h3>
              <a-tag color="blue">{{ item.categoryName }}</a-tag>
            </div>
            <div class="card-meta">
              <span><UserOutlined /> {{ item.publisherName }}</span>
              <span><CalendarOutlined /> {{ formatDateTime(item.publishTime) }}</span>
              <span v-if="item.forceConfirm === 1" class="force-confirm">
                <SafetyOutlined /> 需确认
              </span>
            </div>
            <div class="card-summary" v-html="highlightKeyword(stripHtml(item.content))"></div>
          </div>
          <div class="card-right">
            <div class="read-status" :class="item.isRead ? 'read' : 'unread'">
              {{ item.isRead ? '已阅' : '未阅' }}
            </div>
            <RightOutlined />
          </div>
        </div>
      </div>

      <div class="section-title">
        {{ activeTab === 'active' ? '全部信息' : '归档信息' }}
        <span class="count-badge">{{ filteredAnnouncements.length }} 条</span>
      </div>

      <div v-if="filteredAnnouncements.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">
          <InboxOutlined />
        </div>
        <p class="empty-text">暂无信息</p>
        <p class="empty-desc">{{ activeTab === 'active' ? '当前没有需要查看的信息' : '暂无已过期的归档信息' }}</p>
      </div>

      <div v-else class="announcement-list">
        <div
          v-for="item in displayedAnnouncements"
          :key="item.id"
          class="announcement-card"
          :class="[getPriorityClass(item.priority), { 'unread-card': !item.isRead }]"
          @click="viewDetail(item)"
        >
          <div class="card-left">
            <a-badge v-if="!item.isRead" color="red" :offset="[2, 2]">
              <div class="priority-badge" :class="'badge-' + item.priority">
                {{ getPriorityText(item.priority) }}
              </div>
            </a-badge>
            <a-badge v-else>
              <div class="priority-badge" :class="'badge-' + item.priority">
                {{ getPriorityText(item.priority) }}
              </div>
            </a-badge>
          </div>
          <div class="card-content">
            <div class="card-header">
              <h3 class="card-title" v-html="highlightKeyword(item.title)"></h3>
              <a-tag color="blue">{{ item.categoryName }}</a-tag>
            </div>
            <div class="card-meta">
              <span><UserOutlined /> {{ item.publisherName }}</span>
              <span><CalendarOutlined /> {{ formatDateTime(item.publishTime) }}</span>
              <span v-if="item.forceConfirm === 1" class="force-confirm">
                <SafetyOutlined /> 需确认
              </span>
              <span v-if="activeTab === 'archived'" class="archived-tag">
                <ClockCircleOutlined /> 已归档
              </span>
            </div>
            <div class="card-summary" v-html="highlightKeyword(stripHtml(item.content))"></div>
            <div v-if="item.attachments && item.attachments.length > 0" class="card-attachments">
              <span v-for="(att, idx) in item.attachments" :key="idx" class="attachment-item">
                <PaperClipOutlined /> {{ att.fileName }}
              </span>
            </div>
          </div>
          <div class="card-right">
            <div class="read-status" :class="item.isRead ? 'read' : 'unread'">
              {{ item.isRead ? '已阅' : '未阅' }}
            </div>
            <RightOutlined />
          </div>
        </div>

        <div v-if="hasMore" class="load-more" @click="loadMore">
          <a-button type="text" :loading="loadingMore">
            加载更多
          </a-button>
        </div>
      </div>
    </div>

    <a-modal
      v-model:open="showDetailModal"
      title="信息详情"
      :footer="null"
      :closable="true"
      width="900px"
      @cancel="handleDetailClose"
    >
      <div v-if="currentAnnouncement" class="detail-content">
        <div class="detail-header">
          <div class="detail-priority" :class="'badge-' + currentAnnouncement.priority">
            {{ getPriorityText(currentAnnouncement.priority) }}
          </div>
          <h2 class="detail-title">{{ currentAnnouncement.title }}</h2>
          <div class="detail-tags">
            <a-tag color="blue">{{ currentAnnouncement.categoryName }}</a-tag>
            <a-tag v-if="currentAnnouncement.isTop === 1" color="red">置顶</a-tag>
            <a-tag v-if="currentAnnouncement.forceConfirm === 1" color="orange">需确认</a-tag>
            <a-tag v-if="currentAnnouncement.importance === 4" color="#8b0000">特急</a-tag>
          </div>
        </div>

        <div class="detail-meta">
          <span><UserOutlined /> 发布者：{{ currentAnnouncement.publisherName }}</span>
          <span><CalendarOutlined /> 发布时间：{{ formatDateTime(currentAnnouncement.publishTime) }}</span>
          <span><ClockCircleOutlined /> 有效期：{{ formatDate(currentAnnouncement.startDate) }} ~ {{ formatDate(currentAnnouncement.endDate) }}</span>
        </div>

        <a-divider />

        <div class="detail-body" v-html="currentAnnouncement.content"></div>

        <div v-if="currentAnnouncement.attachments && currentAnnouncement.attachments.length > 0" class="detail-attachments">
          <h4><PaperClipOutlined /> 附加材料</h4>
          <div class="attachment-list">
            <a
              v-for="(att, idx) in currentAnnouncement.attachments"
              :key="idx"
              class="attachment-link"
              :href="getAttachmentUrl(att.filePath)"
              target="_blank"
            >
              <FileOutlined />
              <span class="attachment-name">{{ att.fileName }}</span>
              <span class="attachment-size">({{ formatFileSize(att.fileSize) }})</span>
              <DownloadOutlined />
            </a>
          </div>
        </div>

        <div class="detail-statistics">
          <a-descriptions :column="3" bordered size="small">
            <a-descriptions-item label="已阅人数">
              <span class="stat-number read">{{ currentAnnouncement.readCount || 0 }}</span>
            </a-descriptions-item>
            <a-descriptions-item label="待阅人数">
              <span class="stat-number unread">{{ (currentAnnouncement.totalCount || 0) - (currentAnnouncement.readCount || 0) }}</span>
            </a-descriptions-item>
            <a-descriptions-item label="阅读率">
              <span class="stat-number rate">{{ getReadRate() }}%</span>
            </a-descriptions-item>
          </a-descriptions>
        </div>

        <div v-if="hotQAList.length > 0" class="hot-qa-section">
          <div class="section-sub-title"><FireOutlined /> 热门问答</div>
          <div class="hot-qa-cards">
            <div v-for="(qa, idx) in hotQAList" :key="qa.id" class="hot-qa-card">
              <div class="hot-qa-rank">{{ idx + 1 }}</div>
              <div class="hot-qa-body">
                <div class="hot-qa-question">
                  <span class="hot-qa-user">{{ qa.isAnonymous ? '匿名用户' : qa.userName }}</span>
                  <span class="hot-qa-text">{{ qa.content }}</span>
                  <span class="hot-qa-likes"><LikeOutlined /> {{ qa.likeCount || 0 }}</span>
                </div>
                <div v-if="qa.officialReply" class="hot-qa-reply">
                  <SafetyOutlined class="official-icon" />
                  <span>官方回复：{{ qa.officialReply }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-actions">
          <a-button @click="handleOpenVersionHistory">
            <HistoryOutlined /> 版本历史
          </a-button>
          <a-button v-if="currentAnnouncement.forceConfirm === 1 && !currentAnnouncement.isConfirmed" type="primary" @click="handleConfirm" :loading="confirming">
            <SafetyOutlined /> 确认知晓
          </a-button>
          <a-button @click="handleDetailClose">关闭</a-button>
        </div>

        <a-divider>评论区</a-divider>

        <div class="comment-section">
          <div class="comment-toolbar">
            <a-radio-group v-model:value="commentSortBy" button-style="solid" size="small" @change="fetchComments">
              <a-radio-button value="latest">最新</a-radio-button>
              <a-radio-button value="hot">最热</a-radio-button>
            </a-radio-group>
            <span class="comment-total">{{ commentTotal }} 条评论</span>
          </div>

          <div class="comment-input-area">
            <a-textarea
              v-model:value="commentContent"
              placeholder="发表评论... 输入@可提及他人"
              :auto-size="{ minRows: 2, maxRows: 4 }"
            />
            <div class="comment-input-actions">
              <a-checkbox v-model:checked="commentAnonymous">匿名发布</a-checkbox>
              <a-button type="primary" size="small" :loading="submittingComment" @click="handleSubmitComment">
                发送
              </a-button>
            </div>
          </div>

          <div v-if="mentionDropdownVisible" class="mention-dropdown">
            <div
              v-for="user in mentionUsers"
              :key="user.id"
              class="mention-item"
              @click="selectMention(user)"
            >
              {{ user.name }}
            </div>
          </div>

          <div class="comment-list">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="comment-main">
                <div class="comment-avatar">
                  <a-avatar v-if="!comment.isAnonymous" :size="32" :src="comment.avatarUrl">
                    {{ (comment.userName || '?')[0] }}
                  </a-avatar>
                  <a-avatar v-else :size="32" style="background: #bbb">匿</a-avatar>
                </div>
                <div class="comment-body">
                  <div class="comment-header">
                    <span class="comment-username">{{ comment.isAnonymous ? '匿名用户' : comment.userName }}</span>
                    <span class="comment-time">{{ formatDateTime(comment.createdAt) }}</span>
                  </div>
                  <div class="comment-text" v-html="renderMentions(comment.content)"></div>
                  <div class="comment-actions">
                    <span class="comment-action" @click="handleToggleLike(comment)">
                      <LikeOutlined :style="{ color: comment.isLiked ? '#1890ff' : undefined }" />
                      {{ comment.likeCount || 0 }}
                    </span>
                    <span class="comment-action" @click="openReply(comment)">
                      <MessageOutlined /> 回复
                    </span>
                  </div>
                </div>
              </div>

              <div v-if="replyingTo === comment.id" class="reply-input-area">
                <a-textarea
                  v-model:value="replyContent"
                  placeholder="回复..."
                  :auto-size="{ minRows: 1, maxRows: 3 }"
                />
                <div class="reply-input-actions">
                  <a-checkbox v-model:checked="replyAnonymous">匿名</a-checkbox>
                  <a-button type="primary" size="small" @click="handleSubmitReply(comment)">回复</a-button>
                  <a-button size="small" @click="replyingTo = null">取消</a-button>
                </div>
              </div>

              <div v-if="comment.replies && comment.replies.length > 0" class="comment-replies">
                <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                  <div class="reply-avatar">
                    <a-avatar v-if="!reply.isAnonymous" :size="24" :src="reply.avatarUrl">
                      {{ (reply.userName || '?')[0] }}
                    </a-avatar>
                    <a-avatar v-else :size="24" style="background: #bbb; font-size: 11px">匿</a-avatar>
                  </div>
                  <div class="reply-body">
                    <span class="reply-username">{{ reply.isAnonymous ? '匿名用户' : reply.userName }}</span>
                    <span class="reply-text" v-html="renderMentions(reply.content)"></span>
                    <div class="reply-meta">
                      <span class="reply-time">{{ formatDateTime(reply.createdAt) }}</span>
                      <span class="comment-action" @click="handleToggleLike(reply)">
                        <LikeOutlined :style="{ color: reply.isLiked ? '#1890ff' : undefined }" />
                        {{ reply.likeCount || 0 }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div v-if="commentHasMore" class="comment-load-more">
              <a-button type="link" :loading="loadingComments" @click="loadMoreComments">
                加载更多评论
              </a-button>
            </div>
            <div v-if="comments.length === 0 && !loadingComments" class="comment-empty">
              暂无评论，快来抢沙发
            </div>
          </div>
        </div>
      </div>
    </a-modal>

    <a-modal
      v-model:open="showForceConfirmModal"
      :title="null"
      :footer="null"
      :closable="false"
      :maskClosable="false"
      width="500px"
      class="force-confirm-modal"
    >
      <div v-if="forceConfirmItem" class="force-confirm-content">
        <div class="force-confirm-header">
          <WarningOutlined class="force-confirm-icon" />
          <h3>重要通知</h3>
        </div>
        <div class="force-confirm-body">
          <div class="force-confirm-title">{{ forceConfirmItem.title }}</div>
          <div class="force-confirm-desc" v-html="forceConfirmItem.content"></div>
        </div>
        <div class="force-confirm-actions">
          <a-button type="primary" size="large" block @click="handleForceConfirm" :loading="confirming">
            确认知晓
          </a-button>
        </div>
      </div>
    </a-modal>

    <a-modal
      v-model:open="showSuperUrgentModal"
      :title="null"
      :footer="null"
      :closable="false"
      :maskClosable="false"
      :width="'100%'"
      wrap-class-name="super-urgent-fullscreen"
      class="super-urgent-modal"
    >
      <div v-if="superUrgentItem" class="super-urgent-content">
        <div class="super-urgent-header">
          <div class="super-urgent-badge">特急</div>
          <h2 class="super-urgent-title blinking-text">{{ superUrgentItem.title }}</h2>
        </div>
        <div class="super-urgent-body" v-html="superUrgentItem.content"></div>
        <div class="super-urgent-confirm">
          <div class="super-urgent-hint">
            请输入公告标题最后4个字符以确认：<strong>{{ getLastFourHint(superUrgentItem.title) }}</strong>
          </div>
          <div class="super-urgent-input-row">
            <a-input
              v-model:value="superUrgentConfirmText"
              placeholder="请输入标题最后4个字符"
              style="width: 260px"
              size="large"
              @pressEnter="handleSuperUrgentConfirm"
            />
            <a-button
              type="primary"
              size="large"
              :disabled="!isSuperUrgentConfirmValid"
              :loading="confirming"
              @click="handleSuperUrgentConfirm"
            >
              确认知晓
            </a-button>
          </div>
        </div>
      </div>
    </a-modal>

    <a-modal
      v-model:open="showVersionHistory"
      title="版本历史"
      :footer="null"
      width="800px"
    >
      <div v-if="currentAnnouncement" class="version-history">
        <div v-if="versionList.length === 0" class="version-empty">暂无版本记录</div>
        <div v-else>
          <div class="version-timeline">
            <div
              v-for="ver in versionList"
              :key="ver.versionNumber"
              class="version-item"
              :class="{ selected: selectedVersions.includes(ver.versionNumber) }"
              @click="toggleVersionSelect(ver.versionNumber)"
            >
              <div class="version-dot"></div>
              <div class="version-info">
                <div class="version-title">V{{ ver.versionNumber }} - {{ ver.changeSummary || '更新' }}</div>
                <div class="version-meta">{{ formatDateTime(ver.createdAt) }} · {{ ver.operatorName || '系统' }}</div>
              </div>
              <a-checkbox :checked="selectedVersions.includes(ver.versionNumber)" />
            </div>
          </div>
          <div v-if="selectedVersions.length === 2" class="version-compare-actions">
            <a-button type="primary" @click="compareVersions">对比版本</a-button>
          </div>
          <div v-if="versionDiffHtml" class="version-diff">
            <div class="version-diff-header">
              V{{ selectedVersions[0] }} → V{{ selectedVersions[1] }}
            </div>
            <div class="version-diff-body" v-html="versionDiffHtml"></div>
          </div>
        </div>
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  UserOutlined,
  CalendarOutlined,
  ClockCircleOutlined,
  RightOutlined,
  InboxOutlined,
  PaperClipOutlined,
  FileOutlined,
  DownloadOutlined,
  PushpinOutlined,
  WarningOutlined,
  SafetyOutlined,
  BellOutlined,
  FieldTimeOutlined,
  FireOutlined,
  LikeOutlined,
  MessageOutlined,
  HistoryOutlined
} from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import {
  getCategories,
  getAnnouncements,
  getArchivedAnnouncements,
  getAnnouncementDetail,
  confirmAnnouncement,
  getUnreadCount,
  clearAllUnread,
  getUnconfirmedAnnouncements,
  getComments,
  addComment,
  toggleCommentLike,
  getHotQA,
  getVersionHistory,
  getVersion,
  reportReadDuration,
  getPendingAnnouncements,
  getSystemMessages,
  getSystemMessageUnreadCount,
  markMessageRead,
  markAllMessagesRead
} from '@/api/employeeAnnouncement'

const loading = ref(false)
const loadingMore = ref(false)
const confirming = ref(false)
const categories = ref([])
const announcements = ref([])
const archivedAnnouncements = ref([])
const unreadCount = ref(0)
const searchKeyword = ref('')
const filterCategory = ref('all')
const filterPriority = ref('all')
const filterReadStatus = ref('all')
const activeTab = ref('active')
const showUnreadOnly = ref(false)
const pageSize = ref(10)
const currentPage = ref(1)

const showDetailModal = ref(false)
const showForceConfirmModal = ref(false)
const showSuperUrgentModal = ref(false)
const showVersionHistory = ref(false)
const currentAnnouncement = ref(null)
const forceConfirmItem = ref(null)
const forceConfirmList = ref([])
const superUrgentItem = ref(null)
const superUrgentConfirmText = ref('')

const pendingList = ref([])
let countdownInterval = null

const systemMessages = ref([])
const systemUnreadCount = ref(0)
const messagePanelVisible = ref(false)

const comments = ref([])
const commentTotal = ref(0)
const commentSortBy = ref('latest')
const commentContent = ref('')
const commentAnonymous = ref(false)
const submittingComment = ref(false)
const loadingComments = ref(false)
const commentPage = ref(1)
const commentPageSize = 20
const commentHasMore = ref(false)
const replyingTo = ref(null)
const replyContent = ref('')
const replyAnonymous = ref(false)
const mentionDropdownVisible = ref(false)
const mentionUsers = ref([])

const hotQAList = ref([])

const versionList = ref([])
const selectedVersions = ref([])
const versionDiffHtml = ref('')

const readEnterTime = ref(null)
let visibilityHandler = null

const urgentAnnouncements = computed(() => {
  return announcements.value.filter(item =>
    (item.priority === 'urgent' || item.importance === 4) && !item.isRead
  )
})

const pinnedAnnouncements = computed(() => {
  return announcements.value.filter(item => item.isTop === 1)
})

const allAnnouncements = computed(() => {
  return activeTab.value === 'active' ? announcements.value : archivedAnnouncements.value
})

const filteredAnnouncements = computed(() => {
  let result = [...allAnnouncements.value]

  if (activeTab.value === 'active') {
    result = result.filter(item => item.isTop !== 1)
  }

  if (filterCategory.value !== 'all') {
    result = result.filter(item => item.categoryId === filterCategory.value)
  }

  if (filterPriority.value !== 'all') {
    result = result.filter(item => item.priority === filterPriority.value)
  }

  if (filterReadStatus.value !== 'all') {
    result = result.filter(item =>
      filterReadStatus.value === 'read' ? item.isRead : !item.isRead
    )
  }

  if (showUnreadOnly.value) {
    result = result.filter(item => !item.isRead)
  }

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    result = result.filter(item =>
      item.title.toLowerCase().includes(keyword) ||
      stripHtml(item.content).toLowerCase().includes(keyword)
    )
  }

  return result
})

const displayedAnnouncements = computed(() => {
  const endIndex = currentPage.value * pageSize.value
  return filteredAnnouncements.value.slice(0, endIndex)
})

const hasMore = computed(() => {
  return displayedAnnouncements.value.length < filteredAnnouncements.value.length
})

const isSuperUrgentConfirmValid = computed(() => {
  if (!superUrgentItem.value) return false
  const lastFour = getLastFour(superUrgentItem.value.title)
  return superUrgentConfirmText.value === lastFour
})

const getLastFour = (title) => {
  if (!title) return ''
  return title.slice(-4)
}

const getLastFourHint = (title) => {
  const lastFour = getLastFour(title)
  if (!lastFour) return ''
  return lastFour.split('').map(() => '○').join('')
}

const getPriorityClass = (priority) => {
  const classes = {
    normal: 'priority-normal',
    attention: 'priority-attention',
    urgent: 'priority-urgent',
    superurgent: 'priority-superurgent'
  }
  return classes[priority] || 'priority-normal'
}

const getPriorityText = (priority) => {
  const texts = {
    normal: '常规',
    attention: '关注',
    urgent: '紧急',
    superurgent: '特急'
  }
  return texts[priority] || '常规'
}

const getPriorityColor = (importance) => {
  const colors = { 1: 'blue', 2: 'orange', 3: 'red', 4: '#8b0000' }
  return colors[importance] || 'blue'
}

const stripHtml = (html) => {
  if (!html) return ''
  return html.replace(/<[^>]*>/g, '').substring(0, 150)
}

const highlightKeyword = (text) => {
  if (!searchKeyword.value || !text) return text
  const regex = new RegExp(`(${searchKeyword.value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')})`, 'gi')
  return text.replace(regex, '<span class="highlight">$1</span>')
}

const renderMentions = (content) => {
  if (!content) return ''
  return content.replace(/@(\S+)/g, '<span class="mention-tag">@$1</span>')
}

const formatDate = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD')
}

const formatDateTime = (date) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const formatFileSize = (bytes) => {
  if (!bytes) return '0B'
  if (bytes < 1024) return bytes + 'B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + 'KB'
  return (bytes / (1024 * 1024)).toFixed(2) + 'MB'
}

const getAvatarUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  if (url.startsWith('/')) return url
  return '/' + url
}

const getAttachmentUrl = (url) => {
  return getAvatarUrl(url)
}

const getReadRate = () => {
  const read = currentAnnouncement.value?.readCount || 0
  const total = currentAnnouncement.value?.totalCount || 0
  if (total === 0) return 0
  return ((read / total) * 100).toFixed(1)
}

const getCountdown = (endDate) => {
  if (!endDate) return ''
  const end = dayjs(endDate)
  const now = dayjs()
  const diff = end.diff(now)
  if (diff <= 0) return '已过期'
  const hours = Math.floor(diff / 3600000)
  const minutes = Math.floor((diff % 3600000) / 60000)
  if (hours > 24) return `${Math.floor(hours / 24)}天${hours % 24}小时`
  if (hours > 0) return `${hours}时${minutes}分`
  return `${minutes}分钟`
}

const startReadTracking = () => {
  readEnterTime.value = Date.now()
  visibilityHandler = () => {
    if (document.hidden && readEnterTime.value) {
      reportCurrentDuration()
    } else if (!document.hidden && showDetailModal.value) {
      readEnterTime.value = Date.now()
    }
  }
  document.addEventListener('visibilitychange', visibilityHandler)
}

const reportCurrentDuration = () => {
  if (!readEnterTime.value || !currentAnnouncement.value) return
  const duration = Math.floor((Date.now() - readEnterTime.value) / 1000)
  readEnterTime.value = null
  if (duration <= 0 || duration > 7200) return
  reportReadDuration({
    announcementId: currentAnnouncement.value.id,
    durationSeconds: duration
  }).catch(() => {})
}

const stopReadTracking = () => {
  if (visibilityHandler) {
    document.removeEventListener('visibilitychange', visibilityHandler)
    visibilityHandler = null
  }
  reportCurrentDuration()
}

const handleFilter = () => {
  currentPage.value = 1
}

const handleSearch = () => {
  currentPage.value = 1
}

const handleTabChange = () => {
  currentPage.value = 1
  if (activeTab.value === 'archived') {
    fetchArchivedAnnouncements()
  }
}

const loadMore = () => {
  loadingMore.value = true
  setTimeout(() => {
    currentPage.value++
    loadingMore.value = false
  }, 500)
}

const viewDetail = async (item) => {
  if (item.importance === 4 && !item.isConfirmed) {
    superUrgentItem.value = item
    superUrgentConfirmText.value = ''
    showSuperUrgentModal.value = true
    readEnterTime.value = Date.now()
    startReadTracking()
    return
  }
  try {
    const res = await getAnnouncementDetail(item.id)
    currentAnnouncement.value = res.data
    showDetailModal.value = true
    commentPage.value = 1
    comments.value = []
    hotQAList.value = []
    fetchComments()
    fetchHotQA()
    startReadTracking()
    if (!item.isRead) {
      item.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    }
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

const handleDetailClose = () => {
  stopReadTracking()
  showDetailModal.value = false
  currentAnnouncement.value = null
  comments.value = []
  hotQAList.value = []
  replyingTo.value = null
  versionList.value = []
  selectedVersions.value = []
  versionDiffHtml.value = ''
}

const handleConfirm = async () => {
  if (!currentAnnouncement.value) return
  confirming.value = true
  try {
    await confirmAnnouncement(currentAnnouncement.value.id)
    message.success('确认成功')
    currentAnnouncement.value.isConfirmed = true
    showDetailModal.value = false
  } catch (error) {
    console.error('确认失败:', error)
  } finally {
    confirming.value = false
  }
}

const handleForceConfirm = async () => {
  if (!forceConfirmItem.value) return
  confirming.value = true
  try {
    await confirmAnnouncement(forceConfirmItem.value.id)
    message.success('确认成功')
    forceConfirmList.value.shift()
    if (forceConfirmList.value.length > 0) {
      forceConfirmItem.value = forceConfirmList.value[0]
    } else {
      showForceConfirmModal.value = false
      forceConfirmItem.value = null
    }
  } catch (error) {
    console.error('确认失败:', error)
  } finally {
    confirming.value = false
  }
}

const handleSuperUrgentConfirm = async () => {
  if (!superUrgentItem.value || !isSuperUrgentConfirmValid.value) return
  confirming.value = true
  try {
    await confirmAnnouncement(superUrgentItem.value.id)
    message.success('确认成功')
    const item = superUrgentItem.value
    item.isConfirmed = true
    showSuperUrgentModal.value = false
    superUrgentItem.value = null
    superUrgentConfirmText.value = ''
    viewDetail(item)
  } catch (error) {
    console.error('确认失败:', error)
  } finally {
    confirming.value = false
  }
}

const handleClearAllUnread = () => {
  Modal.confirm({
    title: '确认操作',
    content: '确定要将所有信息标记为已阅吗？',
    okText: '确认',
    cancelText: '取消',
    onOk: async () => {
      try {
        await clearAllUnread()
        message.success('已清空所有待阅标记')
        unreadCount.value = 0
        announcements.value.forEach(item => {
          item.isRead = true
        })
      } catch (error) {
        console.error('清空失败:', error)
      }
    }
  })
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categories.value = res.data
  } catch (error) {
    console.error('获取类别失败:', error)
  }
}

const fetchAnnouncements = async () => {
  loading.value = true
  try {
    const res = await getAnnouncements()
    announcements.value = res.data
  } catch (error) {
    console.error('获取信息列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchArchivedAnnouncements = async () => {
  try {
    const res = await getArchivedAnnouncements()
    archivedAnnouncements.value = res.data
  } catch (error) {
    console.error('获取归档信息失败:', error)
  }
}

const fetchUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data.unreadCount || 0
  } catch (error) {
    console.error('获取待阅数量失败:', error)
  }
}

const fetchUnconfirmedAnnouncements = async () => {
  try {
    const res = await getUnconfirmedAnnouncements()
    forceConfirmList.value = res.data || []
    if (forceConfirmList.value.length > 0) {
      forceConfirmItem.value = forceConfirmList.value[0]
      showForceConfirmModal.value = true
    }
  } catch (error) {
    console.error('获取待确认信息失败:', error)
  }
}

const fetchPendingAnnouncements = async () => {
  try {
    const res = await getPendingAnnouncements()
    pendingList.value = res.data || []
  } catch (error) {
    console.error('获取待处理信息失败:', error)
  }
}

const fetchSystemMessages = async () => {
  try {
    const res = await getSystemMessages()
    systemMessages.value = res.data || []
  } catch (error) {
    console.error('获取系统消息失败:', error)
  }
}

const fetchSystemUnreadCount = async () => {
  try {
    const res = await getSystemMessageUnreadCount()
    systemUnreadCount.value = res.data.unreadCount || 0
  } catch (error) {
    console.error('获取未读消息数失败:', error)
  }
}

const toggleMessagePanel = () => {
  messagePanelVisible.value = !messagePanelVisible.value
  if (messagePanelVisible.value) {
    fetchSystemMessages()
  }
}

const handleMessageClick = async (msg) => {
  if (!msg.isRead) {
    try {
      await markMessageRead(msg.id)
      msg.isRead = true
      systemUnreadCount.value = Math.max(0, systemUnreadCount.value - 1)
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

const handleMarkAllMessagesRead = async () => {
  try {
    await markAllMessagesRead()
    systemMessages.value.forEach(m => { m.isRead = true })
    systemUnreadCount.value = 0
    message.success('已全部标记为已读')
  } catch (error) {
    console.error('全部已读失败:', error)
  }
}

const fetchComments = async () => {
  if (!currentAnnouncement.value) return
  loadingComments.value = true
  try {
    const res = await getComments(currentAnnouncement.value.id, commentSortBy.value)
    const data = res.data || {}
    comments.value = data.comments || data.list || []
    commentTotal.value = data.total || comments.value.length
    commentHasMore.value = comments.value.length < commentTotal.value
  } catch (error) {
    console.error('获取评论失败:', error)
  } finally {
    loadingComments.value = false
  }
}

const loadMoreComments = async () => {
  if (!currentAnnouncement.value) return
  commentPage.value++
  loadingComments.value = true
  try {
    const res = await getComments(currentAnnouncement.value.id, commentSortBy.value)
    const data = res.data || {}
    const newComments = data.comments || data.list || []
    comments.value = [...comments.value, ...newComments.slice(comments.value.length)]
    commentHasMore.value = comments.value.length < commentTotal.value
  } catch (error) {
    console.error('加载更多评论失败:', error)
  } finally {
    loadingComments.value = false
  }
}

const handleSubmitComment = async () => {
  if (!commentContent.value.trim() || !currentAnnouncement.value) return
  submittingComment.value = true
  try {
    await addComment(currentAnnouncement.value.id, {
      content: commentContent.value.trim(),
      isAnonymous: commentAnonymous.value
    })
    commentContent.value = ''
    commentAnonymous.value = false
    message.success('评论成功')
    fetchComments()
  } catch (error) {
    console.error('评论失败:', error)
  } finally {
    submittingComment.value = false
  }
}

const openReply = (comment) => {
  replyingTo.value = comment.id
  replyContent.value = `@${comment.isAnonymous ? '匿名用户' : comment.userName} `
  replyAnonymous.value = false
}

const handleSubmitReply = async (parentComment) => {
  if (!replyContent.value.trim() || !currentAnnouncement.value) return
  submittingComment.value = true
  try {
    await addComment(currentAnnouncement.value.id, {
      content: replyContent.value.trim(),
      parentId: parentComment.id,
      isAnonymous: replyAnonymous.value
    })
    replyContent.value = ''
    replyAnonymous.value = false
    replyingTo.value = null
    message.success('回复成功')
    fetchComments()
  } catch (error) {
    console.error('回复失败:', error)
  } finally {
    submittingComment.value = false
  }
}

const handleToggleLike = async (comment) => {
  try {
    await toggleCommentLike(comment.id)
    comment.isLiked = !comment.isLiked
    comment.likeCount = (comment.likeCount || 0) + (comment.isLiked ? 1 : -1)
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const fetchHotQA = async () => {
  if (!currentAnnouncement.value) return
  try {
    const res = await getHotQA(currentAnnouncement.value.id)
    hotQAList.value = (res.data || []).slice(0, 3)
  } catch (error) {
    console.error('获取热门问答失败:', error)
  }
}

const handleOpenVersionHistory = async () => {
  if (!currentAnnouncement.value) return
  try {
    const res = await getVersionHistory(currentAnnouncement.value.id)
    versionList.value = res.data || []
    selectedVersions.value = []
    versionDiffHtml.value = ''
    showVersionHistory.value = true
  } catch (error) {
    console.error('获取版本历史失败:', error)
  }
}

const toggleVersionSelect = (versionNumber) => {
  const idx = selectedVersions.value.indexOf(versionNumber)
  if (idx >= 0) {
    selectedVersions.value.splice(idx, 1)
  } else {
    if (selectedVersions.value.length >= 2) {
      selectedVersions.value.shift()
    }
    selectedVersions.value.push(versionNumber)
  }
  versionDiffHtml.value = ''
}

const compareVersions = async () => {
  if (selectedVersions.value.length !== 2 || !currentAnnouncement.value) return
  try {
    const [v1Res, v2Res] = await Promise.all([
      getVersion(currentAnnouncement.value.id, selectedVersions.value[0]),
      getVersion(currentAnnouncement.value.id, selectedVersions.value[1])
    ])
    const oldText = v1Res.data?.content || ''
    const newText = v2Res.data?.content || ''
    versionDiffHtml.value = simpleDiff(oldText, newText)
  } catch (error) {
    console.error('版本对比失败:', error)
  }
}

const simpleDiff = (oldStr, newStr) => {
  const oldLines = oldStr.split('\n')
  const newLines = newStr.split('\n')
  const result = []
  const maxLen = Math.max(oldLines.length, newLines.length)
  for (let i = 0; i < maxLen; i++) {
    const o = oldLines[i]
    const n = newLines[i]
    if (o === undefined && n !== undefined) {
      result.push(`<div class="diff-added">+ ${escapeHtml(n)}</div>`)
    } else if (n === undefined && o !== undefined) {
      result.push(`<div class="diff-removed">- ${escapeHtml(o)}</div>`)
    } else if (o !== n) {
      result.push(`<div class="diff-removed">- ${escapeHtml(o)}</div>`)
      result.push(`<div class="diff-added">+ ${escapeHtml(n)}</div>`)
    } else {
      result.push(`<div class="diff-unchanged">&nbsp; ${escapeHtml(o)}</div>`)
    }
  }
  return result.join('')
}

const escapeHtml = (str) => {
  if (!str) return ''
  return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
}

const selectMention = (user) => {
  commentContent.value += `${user.name} `
  mentionDropdownVisible.value = false
}

watch(commentContent, (val) => {
  const atIndex = val.lastIndexOf('@')
  if (atIndex >= 0) {
    const afterAt = val.slice(atIndex + 1)
    if (afterAt.length > 0 && !afterAt.includes(' ')) {
      mentionDropdownVisible.value = true
    } else {
      mentionDropdownVisible.value = false
    }
  } else {
    mentionDropdownVisible.value = false
  }
})

const startCountdown = () => {
  countdownInterval = setInterval(() => {
    pendingList.value.forEach(item => {
      if (item.endDate) {
        item._cdTick = Date.now()
      }
    })
  }, 60000)
}

onMounted(() => {
  fetchCategories()
  fetchAnnouncements()
  fetchUnreadCount()
  fetchUnconfirmedAnnouncements()
  fetchPendingAnnouncements()
  fetchSystemUnreadCount()
  startCountdown()
})

onBeforeUnmount(() => {
  stopReadTracking()
  if (countdownInterval) {
    clearInterval(countdownInterval)
    countdownInterval = null
  }
})
</script>

<style scoped>
.urgent-banner {
  background: linear-gradient(90deg, #fff1f0 0%, #ffebe8 100%);
  border-bottom: 2px solid #ff4d4f;
  padding: 12px 24px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.urgent-content {
  display: flex;
  align-items: center;
  gap: 16px;
  max-width: 1400px;
  margin: 0 auto;
}

.urgent-icon {
  font-size: 24px;
  color: #ff4d4f;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.urgent-list {
  flex: 1;
  display: flex;
  gap: 24px;
  overflow-x: auto;
}

.urgent-item {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  white-space: nowrap;
}

.urgent-tag {
  background: #ff4d4f;
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.urgent-title {
  color: #cf1322;
  font-weight: 500;
}

.top-bar {
  position: fixed;
  top: 16px;
  right: 24px;
  z-index: 200;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.top-bar-left {
  position: relative;
  cursor: pointer;
}

.notification-bell {
  font-size: 22px;
  color: #666;
  background: white;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
  transition: all 0.3s;
}

.notification-bell:hover {
  color: #1890ff;
  transform: scale(1.1);
}

.notification-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  background: #ff4d4f;
  color: white;
  font-size: 10px;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  padding: 0 4px;
}

.message-panel {
  position: absolute;
  top: 48px;
  right: 0;
  width: 360px;
  max-height: 480px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  overflow: hidden;
  z-index: 201;
}

.message-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  font-weight: 600;
}

.message-panel-body {
  max-height: 400px;
  overflow-y: auto;
}

.message-empty {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.message-item {
  display: flex;
  gap: 12px;
  padding: 14px 16px;
  cursor: pointer;
  transition: background 0.2s;
  position: relative;
}

.message-item:hover {
  background: #fafafa;
}

.message-item.unread {
  background: #f0f7ff;
}

.message-item-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #1890ff;
  flex-shrink: 0;
  margin-top: 6px;
}

.message-item-content {
  flex: 1;
  min-width: 0;
}

.message-item-title {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.message-item-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.pending-section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 0 0;
}

.pending-cards {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.pending-card {
  min-width: 260px;
  max-width: 320px;
  background: white;
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 4px solid #faad14;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  flex-shrink: 0;
}

.pending-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.pending-card.priority-superurgent {
  border-left-color: #8b0000;
  background: linear-gradient(135deg, #fff5f5 0%, #ffe8e8 100%);
}

.pending-card.priority-urgent {
  border-left-color: #ff4d4f;
}

.pending-card.priority-attention {
  border-left-color: #faad14;
}

.pending-card.priority-normal {
  border-left-color: #1890ff;
}

.pending-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.pending-countdown {
  font-size: 12px;
  color: #ff4d4f;
  font-weight: 500;
}

.pending-card-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pending-card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #999;
}

.force-confirm-label {
  color: #fa8c16;
  font-weight: 500;
  font-size: 12px;
  background: #fff7e6;
  padding: 2px 8px;
  border-radius: 4px;
}

.main-content {
  padding: 0;
  max-width: 1200px;
  margin: 0 auto;
}

.filter-section {
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.filter-row {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 20px 0 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-sub-title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin: 24px 0 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.count-badge {
  font-size: 13px;
  color: #999;
  font-weight: normal;
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 10px;
}

.pinned-section {
  margin-bottom: 24px;
}

.announcement-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.announcement-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s;
  border-left: 4px solid transparent;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.announcement-card:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.announcement-card.pinned {
  background: linear-gradient(135deg, #fffbe6 0%, #fff7cc 100%);
  border-left-color: #faad14;
}

.announcement-card.priority-urgent {
  border-left-color: #ff4d4f;
}

.announcement-card.priority-attention {
  border-left-color: #faad14;
}

.announcement-card.priority-normal {
  border-left-color: #1890ff;
}

.announcement-card.priority-superurgent {
  border-left-color: #8b0000;
  background: linear-gradient(135deg, #fff5f5 0%, #fff0f0 100%);
}

.announcement-card.unread-card {
  background: #f0f7ff;
}

.card-left {
  position: relative;
}

.priority-badge {
  width: 56px;
  height: 56px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 13px;
  color: white;
}

.badge-normal {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
}

.badge-attention {
  background: linear-gradient(135deg, #faad14 0%, #d48806 100%);
}

.badge-urgent {
  background: linear-gradient(135deg, #ff4d4f 0%, #cf1322 100%);
}

.badge-superurgent {
  background: linear-gradient(135deg, #8b0000 0%, #5c0000 100%);
  box-shadow: 0 0 8px rgba(139, 0, 0, 0.4);
}

.pinned-icon {
  position: absolute;
  top: -8px;
  right: -8px;
  color: #faad14;
  font-size: 18px;
  background: white;
  border-radius: 50%;
  padding: 2px;
}

.card-content {
  flex: 1;
  min-width: 0;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-meta {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #999;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.force-confirm {
  color: #fa8c16;
  font-weight: 500;
}

.archived-tag {
  color: #999;
}

.card-summary {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.card-attachments {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  flex-wrap: wrap;
}

.attachment-item {
  font-size: 12px;
  color: #1890ff;
  display: flex;
  align-items: center;
  gap: 4px;
  background: #e6f7ff;
  padding: 4px 8px;
  border-radius: 4px;
}

.card-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: space-between;
  flex-shrink: 0;
}

.read-status {
  font-size: 12px;
  padding: 4px 10px;
  border-radius: 12px;
  font-weight: 500;
}

.read-status.read {
  background: #f6ffed;
  color: #52c41a;
}

.read-status.unread {
  background: #fff1f0;
  color: #ff4d4f;
}

.empty-state {
  text-align: center;
  padding: 80px 40px;
  background: white;
  border-radius: 12px;
}

.empty-icon {
  font-size: 64px;
  color: #d9d9d9;
  margin-bottom: 16px;
}

.empty-text {
  font-size: 18px;
  color: #666;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: #999;
}

.load-more {
  text-align: center;
  padding: 20px;
}

.detail-content {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-header {
  text-align: center;
  margin-bottom: 20px;
}

.detail-priority {
  display: inline-flex;
  padding: 4px 12px;
  border-radius: 20px;
  color: white;
  font-weight: 500;
  font-size: 13px;
  margin-bottom: 12px;
}

.detail-title {
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px;
}

.detail-tags {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.detail-meta {
  display: flex;
  justify-content: center;
  gap: 24px;
  font-size: 14px;
  color: #666;
  flex-wrap: wrap;
}

.detail-body {
  font-size: 15px;
  line-height: 1.8;
  color: #333;
  margin: 20px 0;
}

.detail-body :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
}

.detail-body :deep(p) {
  margin-bottom: 12px;
}

.detail-attachments {
  margin-top: 24px;
}

.detail-attachments h4 {
  margin: 0 0 12px;
  font-size: 15px;
  font-weight: 600;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.attachment-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #fafafa;
  border-radius: 8px;
  text-decoration: none;
  color: inherit;
  transition: all 0.3s;
}

.attachment-link:hover {
  background: #f0f0f0;
}

.attachment-name {
  flex: 1;
  color: #1890ff;
}

.attachment-size {
  color: #999;
  font-size: 13px;
}

.detail-statistics {
  margin-top: 24px;
}

.stat-number {
  font-size: 20px;
  font-weight: 600;
}

.stat-number.read {
  color: #52c41a;
}

.stat-number.unread {
  color: #ff4d4f;
}

.stat-number.rate {
  color: #1890ff;
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.highlight {
  background: #fff59d;
  padding: 0 2px;
  border-radius: 2px;
  color: #d48806;
}

.hot-qa-section {
  margin-top: 24px;
}

.hot-qa-cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.hot-qa-card {
  display: flex;
  gap: 14px;
  padding: 14px;
  background: #fafafa;
  border-radius: 10px;
  border: 1px solid #f0f0f0;
  transition: all 0.2s;
}

.hot-qa-card:hover {
  border-color: #ffd666;
  box-shadow: 0 2px 8px rgba(250, 173, 20, 0.12);
}

.hot-qa-rank {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff4d4f 0%, #cf1322 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
  flex-shrink: 0;
}

.hot-qa-body {
  flex: 1;
  min-width: 0;
}

.hot-qa-question {
  display: flex;
  align-items: baseline;
  gap: 8px;
  flex-wrap: wrap;
}

.hot-qa-user {
  font-size: 13px;
  color: #1890ff;
  font-weight: 500;
}

.hot-qa-text {
  font-size: 14px;
  color: #333;
  flex: 1;
}

.hot-qa-likes {
  font-size: 12px;
  color: #999;
  flex-shrink: 0;
}

.hot-qa-reply {
  margin-top: 8px;
  padding: 8px 12px;
  background: #e6f7ff;
  border-radius: 6px;
  font-size: 13px;
  color: #096dd9;
  display: flex;
  align-items: center;
  gap: 6px;
}

.official-icon {
  color: #1890ff;
}

.comment-section {
  margin-top: 8px;
}

.comment-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.comment-total {
  font-size: 13px;
  color: #999;
}

.comment-input-area {
  margin-bottom: 16px;
  position: relative;
}

.comment-input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.mention-dropdown {
  position: absolute;
  background: white;
  border: 1px solid #e8e8e8;
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  max-height: 200px;
  overflow-y: auto;
  z-index: 10;
  bottom: 80px;
  left: 0;
}

.mention-item {
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;
}

.mention-item:hover {
  background: #f5f5f5;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.comment-item {
  padding: 12px 0;
  border-bottom: 1px solid #f5f5f5;
}

.comment-main {
  display: flex;
  gap: 12px;
}

.comment-avatar {
  flex-shrink: 0;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.comment-username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-text {
  font-size: 14px;
  color: #555;
  line-height: 1.6;
  word-break: break-word;
}

.comment-actions {
  display: flex;
  gap: 16px;
  margin-top: 8px;
}

.comment-action {
  font-size: 12px;
  color: #999;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
  transition: color 0.2s;
}

.comment-action:hover {
  color: #1890ff;
}

.mention-tag {
  color: #1890ff;
  font-weight: 500;
}

.reply-input-area {
  margin-left: 44px;
  margin-top: 8px;
  padding: 10px;
  background: #fafafa;
  border-radius: 8px;
}

.reply-input-actions {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-top: 8px;
}

.comment-replies {
  margin-left: 44px;
  margin-top: 8px;
  padding-left: 12px;
  border-left: 2px solid #f0f0f0;
}

.reply-item {
  display: flex;
  gap: 8px;
  padding: 8px 0;
}

.reply-avatar {
  flex-shrink: 0;
}

.reply-body {
  flex: 1;
  min-width: 0;
}

.reply-username {
  font-size: 13px;
  font-weight: 500;
  color: #333;
  margin-right: 6px;
}

.reply-text {
  font-size: 13px;
  color: #555;
  line-height: 1.5;
  word-break: break-word;
}

.reply-meta {
  display: flex;
  gap: 16px;
  margin-top: 4px;
}

.reply-time {
  font-size: 12px;
  color: #999;
}

.comment-load-more {
  text-align: center;
  padding: 12px 0;
}

.comment-empty {
  text-align: center;
  padding: 32px 0;
  color: #999;
  font-size: 14px;
}

.version-history {
  max-height: 60vh;
  overflow-y: auto;
}

.version-empty {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

.version-timeline {
  position: relative;
  padding-left: 24px;
  border-left: 2px solid #f0f0f0;
}

.version-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s;
  position: relative;
}

.version-item:hover {
  background: #f5f5f5;
}

.version-item.selected {
  background: #e6f7ff;
  border: 1px solid #91d5ff;
}

.version-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #d9d9d9;
  flex-shrink: 0;
  position: absolute;
  left: -31px;
}

.version-item.selected .version-dot {
  background: #1890ff;
  box-shadow: 0 0 0 4px rgba(24, 144, 255, 0.2);
}

.version-info {
  flex: 1;
}

.version-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.version-meta {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.version-compare-actions {
  text-align: center;
  margin: 16px 0;
}

.version-diff {
  margin-top: 16px;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
}

.version-diff-header {
  padding: 10px 16px;
  background: #fafafa;
  font-size: 14px;
  font-weight: 500;
  color: #333;
  border-bottom: 1px solid #f0f0f0;
}

.version-diff-body {
  padding: 16px;
  font-family: monospace;
  font-size: 13px;
  line-height: 1.8;
  max-height: 400px;
  overflow-y: auto;
}

.version-diff-body :deep(.diff-added) {
  background: #f6ffed;
  color: #389e0d;
  padding: 2px 4px;
}

.version-diff-body :deep(.diff-removed) {
  background: #fff1f0;
  color: #cf1322;
  padding: 2px 4px;
  text-decoration: line-through;
}

.version-diff-body :deep(.diff-unchanged) {
  color: #666;
  padding: 2px 4px;
}

.force-confirm-modal :deep(.ant-modal-content) {
  border-radius: 12px;
  overflow: hidden;
}

.force-confirm-content {
  text-align: center;
}

.force-confirm-header {
  background: linear-gradient(135deg, #fff1f0 0%, #ffccc7 100%);
  padding: 32px 24px;
  margin: -24px -24px 24px;
}

.force-confirm-icon {
  font-size: 48px;
  color: #ff4d4f;
  margin-bottom: 12px;
  animation: pulse 2s infinite;
}

.force-confirm-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #cf1322;
}

.force-confirm-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 16px;
}

.force-confirm-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  max-height: 200px;
  overflow-y: auto;
  text-align: left;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
}

.force-confirm-actions {
  margin-top: 24px;
}

.super-urgent-modal :deep(.ant-modal) {
  max-width: 100%;
  top: 0;
  padding: 0;
  margin: 0;
}

.super-urgent-modal :deep(.ant-modal-content) {
  border-radius: 0;
  min-height: 100vh;
  background: linear-gradient(180deg, #5c0000 0%, #8b0000 30%, #a00 60%, #8b0000 100%);
}

.super-urgent-content {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 40px;
  color: white;
}

.super-urgent-header {
  text-align: center;
  margin-bottom: 40px;
}

.super-urgent-badge {
  display: inline-block;
  background: #ff4d4f;
  color: white;
  font-size: 28px;
  font-weight: 800;
  padding: 8px 32px;
  border-radius: 8px;
  margin-bottom: 24px;
  box-shadow: 0 0 30px rgba(255, 77, 79, 0.6);
  animation: urgent-glow 1.5s infinite alternate;
}

@keyframes urgent-glow {
  from { box-shadow: 0 0 20px rgba(255, 77, 79, 0.4); }
  to { box-shadow: 0 0 40px rgba(255, 77, 79, 0.9); }
}

.blinking-text {
  animation: blink 1s step-end infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}

.super-urgent-title {
  font-size: 36px;
  font-weight: 700;
  color: white;
  margin: 0;
  text-shadow: 0 0 20px rgba(255, 255, 255, 0.3);
}

.super-urgent-body {
  max-width: 700px;
  width: 100%;
  font-size: 16px;
  line-height: 2;
  margin-bottom: 48px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.super-urgent-body :deep(img) {
  max-width: 100%;
  border-radius: 8px;
}

.super-urgent-confirm {
  text-align: center;
}

.super-urgent-hint {
  font-size: 16px;
  margin-bottom: 16px;
  color: rgba(255, 255, 255, 0.9);
}

.super-urgent-hint strong {
  color: #ffd666;
  font-size: 20px;
  letter-spacing: 8px;
}

.super-urgent-input-row {
  display: flex;
  gap: 12px;
  justify-content: center;
  align-items: center;
}

.super-urgent-input-row :deep(.ant-input) {
  background: rgba(255, 255, 255, 0.9);
  border-color: #ffd666;
}

.super-urgent-input-row :deep(.ant-btn-primary) {
  background: #ff4d4f;
  border-color: #ff4d4f;
  font-weight: 600;
}

.super-urgent-input-row :deep(.ant-btn-primary:disabled) {
  background: rgba(255, 77, 79, 0.4);
  border-color: transparent;
}

:deep(.ant-btn-primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s;
}

:deep(.ant-btn-primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}
</style>