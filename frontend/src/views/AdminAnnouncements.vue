<template>
  <div class="admin-announcements-container">
    <div class="main-content">
      <a-row :gutter="[16, 16]">
        <a-col :span="6">
          <a-card class="stat-card" :bordered="false">
            <div class="stat-icon stat-published"><FileTextOutlined /></div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.publishedCount || 0 }}</p>
              <p class="stat-label">已发布信息</p>
            </div>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card class="stat-card" :bordered="false">
            <div class="stat-icon stat-important"><ExclamationCircleOutlined /></div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.importantCount || 0 }}</p>
              <p class="stat-label">紧急/关注/特急</p>
            </div>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card class="stat-card" :bordered="false">
            <div class="stat-icon stat-top"><PushpinOutlined /></div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.topCount || 0 }}</p>
              <p class="stat-label">置顶信息</p>
            </div>
          </a-card>
        </a-col>
        <a-col :span="6">
          <a-card class="stat-card" :bordered="false">
            <div class="stat-icon stat-draft"><EditOutlined /></div>
            <div class="stat-info">
              <p class="stat-value">{{ statistics.scheduledCount || 0 }}</p>
              <p class="stat-label">定时中</p>
            </div>
          </a-card>
        </a-col>
      </a-row>

      <a-card :bordered="false" class="content-card" style="margin-top: 16px">
        <a-tabs v-model:activeKey="activeTab">
          <a-tab-pane key="list" tab="信息列表">
            <div class="tab-toolbar">
              <a-space :size="12" wrap>
                <a-input-search v-model:value="searchKeyword" placeholder="搜索标题或内容" style="width: 240px" @search="fetchAnnouncementList" allow-clear />
                <a-select v-model:value="filterCategoryId" style="width: 140px" @change="fetchAnnouncementList" allow-clear placeholder="选择类别">
                  <a-select-option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.categoryName }}</a-select-option>
                </a-select>
                <a-select v-model:value="filterImportance" style="width: 120px" @change="fetchAnnouncementList" allow-clear placeholder="重要程度">
                  <a-select-option :value="1">常规</a-select-option>
                  <a-select-option :value="2">关注</a-select-option>
                  <a-select-option :value="3">紧急</a-select-option>
                  <a-select-option :value="4">特急</a-select-option>
                </a-select>
                <a-select v-model:value="filterPublishStatus" style="width: 120px" @change="fetchAnnouncementList" allow-clear placeholder="发布状态">
                  <a-select-option :value="0">待发布</a-select-option>
                  <a-select-option :value="1">已发布</a-select-option>
                  <a-select-option :value="2">已撤回</a-select-option>
                  <a-select-option :value="3">定时中</a-select-option>
                </a-select>
              </a-space>
              <a-space>
                <a-button @click="openInfluenceReport"><TrophyOutlined /> 影响力报告</a-button>
                <a-button @click="showCategoryModal = true"><SettingOutlined /> 类别管理</a-button>
                <a-button type="primary" @click="openCreateModal"><PlusOutlined /> 发布信息</a-button>
              </a-space>
            </div>
            <a-table :columns="announcementColumns" :data-source="announcementList" :loading="loading" :pagination="announcementPagination" @change="handleTableChange" row-key="id" size="middle">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'title'">
                  <div class="title-cell">
                    <PushpinOutlined v-if="record.isTop === 1" class="top-icon" />
                    <span class="title-text" @click="viewDetail(record)">{{ record.title }}</span>
                  </div>
                </template>
                <template v-else-if="column.key === 'importance'">
                  <a-tag :color="getImportanceColor(record.importance)">{{ getImportanceText(record.importance) }}</a-tag>
                </template>
                <template v-else-if="column.key === 'publishStatus'">
                  <a-tag :color="getPublishStatusColor(record.publishStatus)">{{ getPublishStatusText(record.publishStatus) }}</a-tag>
                  <div v-if="record.publishStatus === 3 && record.scheduledPublishTime" class="scheduled-time">
                    <ClockCircleOutlined /> {{ formatDateTime(record.scheduledPublishTime) }}
                  </div>
                </template>
                <template v-else-if="column.key === 'version'">
                  <a-button type="link" size="small" @click="openVersionHistory(record)">v{{ record.currentVersion || 1 }}</a-button>
                </template>
                <template v-else-if="column.key === 'action'">
                  <a-space>
                    <a-button type="link" size="small" @click="viewStatistics(record)">统计</a-button>
                    <a-button type="link" size="small" @click="openCommentsModal(record)">评论</a-button>
                    <a-button type="link" size="small" @click="editAnnouncement(record)">编辑</a-button>
                    <a-button v-if="record.publishStatus === 1" type="link" size="small" @click="withdrawAnnouncement(record)">撤回</a-button>
                    <a-button type="link" size="small" danger @click="deleteAnnouncement(record)">删除</a-button>
                  </a-space>
                </template>
              </template>
            </a-table>
          </a-tab-pane>

          <a-tab-pane key="my" tab="我发布的">
            <div class="tab-toolbar">
              <a-button type="primary" @click="openCreateModal"><PlusOutlined /> 发布信息</a-button>
            </div>
            <a-table :columns="myAnnouncementColumns" :data-source="myAnnouncementList" :loading="loading" :pagination="myAnnouncementPagination" @change="handleMyTableChange" row-key="id" size="middle">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'importance'">
                  <a-tag :color="getImportanceColor(record.importance)">{{ getImportanceText(record.importance) }}</a-tag>
                </template>
                <template v-else-if="column.key === 'publishStatus'">
                  <a-tag :color="getPublishStatusColor(record.publishStatus)">{{ getPublishStatusText(record.publishStatus) }}</a-tag>
                  <div v-if="record.publishStatus === 3 && record.scheduledPublishTime" class="scheduled-time">
                    <ClockCircleOutlined /> {{ formatDateTime(record.scheduledPublishTime) }}
                  </div>
                </template>
                <template v-else-if="column.key === 'version'">
                  <a-button type="link" size="small" @click="openVersionHistory(record)">v{{ record.currentVersion || 1 }}</a-button>
                </template>
                <template v-else-if="column.key === 'action'">
                  <a-space>
                    <a-button type="link" size="small" @click="viewStatistics(record)">统计</a-button>
                    <a-button type="link" size="small" @click="openCommentsModal(record)">评论</a-button>
                    <a-button type="link" size="small" @click="editAnnouncement(record)">编辑</a-button>
                    <a-button v-if="record.publishStatus === 1" type="link" size="small" @click="withdrawAnnouncement(record)">撤回</a-button>
                  </a-space>
                </template>
              </template>
            </a-table>
          </a-tab-pane>
        </a-tabs>
      </a-card>
    </div>

    <a-modal v-model:open="showFormModal" :title="isEdit ? '编辑信息' : '发布新信息'" :footer="null" width="960px" :destroyOnClose="true" @cancel="resetForm">
      <a-form :model="formData" layout="vertical" :label-col="{ span: 24 }" :wrapper-col="{ span: 24 }">
        <a-row :gutter="16">
          <a-col :span="16">
            <a-form-item label="标题" required>
              <a-input v-model:value="formData.title" placeholder="请输入信息标题" maxlength="200" show-count />
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="所属类别" required>
              <a-select v-model:value="formData.categoryId" placeholder="请选择类别">
                <a-select-option v-for="cat in categories" :key="cat.id" :value="cat.id">{{ cat.categoryName }}</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="重要程度">
              <a-radio-group v-model:value="formData.importance">
                <a-radio :value="1">常规</a-radio>
                <a-radio :value="2">关注</a-radio>
                <a-radio :value="3">紧急</a-radio>
                <a-radio :value="4">特急</a-radio>
              </a-radio-group>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="顶部展示">
              <a-switch v-model:checked="isTopChecked" @change="handleTopChange" />
              <span class="form-tip">（最多置顶3条信息）</span>
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="8">
            <a-form-item label="强制确认">
              <a-switch v-model:checked="isForceConfirmChecked" @change="handleForceConfirmChange" />
              <span class="form-tip">（员工登录时需确认）</span>
            </a-form-item>
          </a-col>
          <a-col :span="8">
            <a-form-item label="定时发布">
              <a-switch v-model:checked="isScheduledPublish" @change="handleScheduledChange" />
              <span class="form-tip">（设定未来发布时间）</span>
            </a-form-item>
          </a-col>
          <a-col :span="8" v-if="isScheduledPublish">
            <a-form-item label="发布时间" required>
              <a-date-picker v-model:value="formData.scheduledPublishTime" show-time format="YYYY-MM-DD HH:mm" placeholder="选择发布时间" style="width: 100%" :disabled-date="disablePastDate" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="起始日期">
              <a-date-picker v-model:value="formData.publishDate" style="width: 100%" placeholder="选择开始展示日期" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="截止日期">
              <a-date-picker v-model:value="formData.expiryDate" style="width: 100%" placeholder="选择截止展示日期" />
            </a-form-item>
          </a-col>
        </a-row>
        <a-form-item label="接收对象" required>
          <a-radio-group v-model:value="targetType" @change="handleTargetTypeChange">
            <a-radio :value="1">全公司</a-radio>
            <a-radio :value="2">按部门选择</a-radio>
            <a-radio :value="3">指定人员</a-radio>
          </a-radio-group>
          <div v-if="targetType === 2" class="target-selector">
            <a-tree-select v-model:value="selectedDepartmentIds" :tree-data="departmentTree" tree-checkable :show-checked-strategy="SHOW_PARENT" placeholder="请选择部门" :max-tag-count="3" style="width: 100%; margin-top: 12px" :field-names="{ children: 'children', label: 'name', value: 'id' }" />
          </div>
          <div v-if="targetType === 3" class="target-selector">
            <a-select v-model:value="selectedEmployeeIds" mode="multiple" placeholder="请选择员工" style="width: 100%; margin-top: 12px" :max-tag-count="5" :filter-option="filterEmployeeOption" @search="handleEmployeeSearch">
              <a-select-option v-for="emp in employeeList" :key="emp.id" :value="emp.id">{{ emp.name }} - {{ emp.department }}</a-select-option>
            </a-select>
          </div>
        </a-form-item>
        <a-form-item label="详细内容">
          <div class="rich-editor-wrapper">
            <div class="editor-toolbar">
              <a-space :size="4">
                <a-button size="small" @click="execCommand('bold')"><BoldOutlined /></a-button>
                <a-button size="small" @click="execCommand('italic')"><ItalicOutlined /></a-button>
                <a-button size="small" @click="execCommand('underline')"><UnderlineOutlined /></a-button>
                <a-divider type="vertical" />
                <a-button size="small" @click="execCommand('insertUnorderedList')"><UnorderedListOutlined /></a-button>
                <a-button size="small" @click="execCommand('insertOrderedList')"><OrderedListOutlined /></a-button>
                <a-divider type="vertical" />
                <a-select size="small" style="width: 100px" placeholder="字号" @change="handleFontSize">
                  <a-select-option value="1">小</a-select-option>
                  <a-select-option value="3">中</a-select-option>
                  <a-select-option value="5">大</a-select-option>
                  <a-select-option value="7">特大</a-select-option>
                </a-select>
                <a-select size="small" style="width: 100px" placeholder="颜色" @change="handleFontColor">
                  <a-select-option value="#000000">黑色</a-select-option>
                  <a-select-option value="#ff0000">红色</a-select-option>
                  <a-select-option value="#0000ff">蓝色</a-select-option>
                  <a-select-option value="#008000">绿色</a-select-option>
                </a-select>
              </a-space>
            </div>
            <div ref="editorRef" class="editor-content" contenteditable="true" placeholder="请输入详细内容..." @input="handleContentInput"></div>
          </div>
        </a-form-item>
        <a-form-item v-if="isEdit && formData.publishStatus === 1" label="修订说明">
          <a-textarea v-model:value="formData.revisionNote" placeholder="请说明本次修订的内容（发布后编辑将自动保存版本记录）" :rows="2" maxlength="200" show-count />
        </a-form-item>
        <a-form-item label="相关材料">
          <a-upload v-model:file-list="attachmentList" :custom-request="handleUploadAttachment" :before-upload="beforeUploadAttachment" :show-upload-list="true" multiple accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.jpg,.jpeg,.png">
            <a-button><UploadOutlined /> 上传附件</a-button>
            <template #tip><div class="ant-upload-text">支持 PDF、Office文件、图片，单文件不超过 20MB</div></template>
            <template #itemRender="{ originNode, file, actions }">
              <div class="upload-item">
                <div class="upload-item-info">
                  <FileOutlined />
                  <span class="upload-item-name">{{ file.name }}</span>
                  <span class="upload-item-size">({{ formatFileSize(file.size) }})</span>
                </div>
                <div v-if="file.status === 'uploading'" class="upload-progress">
                  <a-progress :percent="file.percent || 0" :show-info="true" size="small" />
                </div>
                <div v-if="file.status === 'done'" class="upload-success">
                  <CheckCircleOutlined style="color: #52c41a" />
                  <a-button type="text" size="small" @click="actions.remove">删除</a-button>
                </div>
                <div v-if="file.status === 'error'" class="upload-error">
                  <CloseCircleOutlined style="color: #ff4d4f" />
                  <span class="error-text">上传失败</span>
                  <a-button type="text" size="small" @click="actions.remove">删除</a-button>
                </div>
              </div>
            </template>
          </a-upload>
        </a-form-item>
      </a-form>
      <div class="modal-footer">
        <a-button @click="resetForm">取消</a-button>
        <a-space>
          <a-button @click="saveAsDraft" :loading="submitting">保存草稿</a-button>
          <a-button v-if="isScheduledPublish" type="default" @click="scheduledPublish" :loading="submitting"><FieldTimeOutlined /> 定时发布</a-button>
          <a-button v-else type="primary" @click="publishAnnouncement" :loading="submitting">立即发布</a-button>
        </a-space>
      </div>
    </a-modal>

    <a-modal v-model:open="showCategoryModal" title="类别管理" :footer="null" width="600px" :destroyOnClose="true">
      <div class="category-toolbar">
        <a-button type="primary" size="small" @click="openCategoryForm"><PlusOutlined /> 新增类别</a-button>
      </div>
      <a-table :columns="categoryColumns" :data-source="categories" :loading="categoryLoading" :pagination="false" row-key="id" size="small">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'default'">{{ record.status === 1 ? '启用' : '禁用' }}</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="editCategory(record)">编辑</a-button>
              <a-button type="link" size="small" danger @click="deleteCategory(record)">删除</a-button>
            </a-space>
          </template>
        </template>
      </a-table>
      <a-modal v-model:open="showCategoryFormModal" :title="isCategoryEdit ? '编辑类别' : '新增类别'" :footer="null" width="400px" :destroyOnClose="true">
        <a-form :model="categoryForm" layout="vertical">
          <a-form-item label="类别名称" required><a-input v-model:value="categoryForm.categoryName" placeholder="请输入类别名称" /></a-form-item>
          <a-form-item label="类别编码" required><a-input v-model:value="categoryForm.categoryCode" placeholder="请输入类别编码" /></a-form-item>
          <a-form-item label="排序"><a-input-number v-model:value="categoryForm.sortOrder" :min="0" style="width: 100%" /></a-form-item>
          <a-form-item label="状态"><a-switch v-model:checked="categoryStatusChecked" /></a-form-item>
        </a-form>
        <div class="modal-footer">
          <a-button @click="showCategoryFormModal = false">取消</a-button>
          <a-button type="primary" @click="saveCategory" :loading="categorySubmitting">确定</a-button>
        </div>
      </a-modal>
    </a-modal>

    <a-modal v-model:open="showStatisticsModal" title="阅览统计" :footer="null" width="780px" :destroyOnClose="true">
      <a-tabs v-model:activeKey="statisticsTab">
        <a-tab-pane key="overview" tab="阅读概览">
          <div v-if="statisticsData" class="statistics-content">
            <div class="statistics-header"><h3>{{ statisticsData.title }}</h3></div>
            <div class="statistics-overview">
              <a-row :gutter="16">
                <a-col :span="6"><div class="overview-card"><p class="overview-value">{{ statisticsData.readCount }}</p><p class="overview-label">已阅人数</p></div></a-col>
                <a-col :span="6"><div class="overview-card"><p class="overview-value">{{ statisticsData.totalCount }}</p><p class="overview-label">总人数</p></div></a-col>
                <a-col :span="6"><div class="overview-card"><p class="overview-value">{{ statisticsData.readRate }}</p><p class="overview-label">阅读率</p></div></a-col>
                <a-col :span="6"><div class="overview-card"><p class="overview-value">{{ statisticsData.confirmedCount || 0 }}</p><p class="overview-label">已确认</p></div></a-col>
              </a-row>
            </div>
            <div class="statistics-progress">
              <h4>阅读进度</h4>
              <a-progress :percent="parseFloat(statisticsData.readRate)" :stroke-color="getProgressColor(parseFloat(statisticsData.readRate))" />
            </div>
            <div class="unread-list">
              <div class="unread-header">
                <h4>未阅人员 ({{ statisticsData.unreadEmployees?.length || 0 }}人)</h4>
                <a-button v-if="statisticsData.unreadEmployees?.length > 0" type="primary" size="small" @click="openReminderModal"><BellOutlined /> 催办</a-button>
              </div>
              <div v-if="statisticsData.unreadEmployees?.length > 0" class="unread-grid">
                <a-tag v-for="emp in statisticsData.unreadEmployees" :key="emp.employeeId" color="default">{{ emp.employeeName }}<span class="dept-tag">{{ emp.department }}</span></a-tag>
              </div>
              <a-empty v-else description="所有人员均已阅读" />
            </div>
          </div>
        </a-tab-pane>
        <a-tab-pane key="analytics" tab="数据分析">
          <div v-if="analyticsData" class="analytics-content">
            <a-row :gutter="16" style="margin-bottom: 16px">
              <a-col :span="6"><a-card size="small" :bordered="false"><a-statistic title="平均阅读时长" :value="analyticsData.avgReadDuration || 0" suffix="秒" /></a-card></a-col>
              <a-col :span="6"><a-card size="small" :bordered="false"><a-statistic title="公告字数" :value="analyticsData.wordCount || 0" suffix="字" /></a-card></a-col>
              <a-col :span="6"><a-card size="small" :bordered="false"><a-statistic title="可能快速划过" :value="analyticsData.isLikelySkimmed ? '是' : '否'" :value-style="analyticsData.isLikelySkimmed ? { color: '#f5222d' } : { color: '#52c41a' }" /></a-card></a-col>
              <a-col :span="6"><a-card size="small" :bordered="false"><a-statistic title="部门阅读效率" :value="analyticsData.deptEfficiencyList?.length || 0" suffix="个部门" /></a-card></a-col>
            </a-row>
            <a-row :gutter="16">
              <a-col :span="12"><a-card title="部门阅读效率" size="small" :bordered="false" class="chart-card"><div ref="deptChartRef" class="chart-container"></div></a-card></a-col>
              <a-col :span="12"><a-card title="阅读趋势" size="small" :bordered="false" class="chart-card"><div ref="trendChartRef" class="chart-container"></div></a-card></a-col>
            </a-row>
            <a-row :gutter="16" style="margin-top: 16px">
              <a-col :span="12"><a-card title="平均阅读时长 vs 字数" size="small" :bordered="false" class="chart-card"><div ref="durationChartRef" class="chart-container"></div></a-card></a-col>
              <a-col :span="12"><a-card title="版本阅读分析" size="small" :bordered="false" class="chart-card"><div ref="versionChartRef" class="chart-container"></div></a-card></a-col>
            </a-row>
          </div>
          <a-empty v-else description="暂无分析数据" />
        </a-tab-pane>
      </a-tabs>
    </a-modal>

    <a-modal v-model:open="showDetailModal" title="信息详情" :footer="null" width="800px" :destroyOnClose="true">
      <div v-if="detailData" class="detail-content">
        <div class="detail-header">
          <h2>{{ detailData.title }}</h2>
          <div class="detail-meta">
            <a-tag :color="getImportanceColor(detailData.importance)">{{ getImportanceText(detailData.importance) }}</a-tag>
            <a-tag :color="getPublishStatusColor(detailData.publishStatus)">{{ getPublishStatusText(detailData.publishStatus) }}</a-tag>
            <span class="meta-item"><FolderOutlined /> {{ detailData.categoryName }}</span>
            <span class="meta-item"><UserOutlined /> {{ detailData.publisherName }}</span>
            <span class="meta-item"><ClockCircleOutlined /> {{ formatDateTime(detailData.publishTime || detailData.createdAt) }}</span>
            <span class="meta-item" v-if="detailData.currentVersion"><HistoryOutlined /> v{{ detailData.currentVersion }}</span>
          </div>
        </div>
        <div class="detail-body" v-html="detailData.content"></div>
        <div v-if="detailData.attachments" class="detail-attachments">
          <h4>相关材料</h4>
          <div class="attachment-list">
            <a v-for="(att, index) in parseAttachments(detailData.attachments)" :key="index" class="attachment-item" :href="getAttachmentUrl(att.url)" target="_blank">
              <FileTextOutlined /><span class="att-name">{{ att.name }}</span><span class="att-size">{{ formatFileSize(att.size) }}</span>
            </a>
          </div>
        </div>
      </div>
    </a-modal>

    <a-modal v-model:open="showVersionHistoryModal" title="版本历史" :footer="null" width="700px" :destroyOnClose="true">
      <div v-if="versionHistory.length > 0" class="version-timeline">
        <a-timeline>
          <a-timeline-item v-for="ver in versionHistory" :key="ver.id" :color="ver.versionNumber === currentAnnouncement.currentVersion ? 'blue' : 'gray'">
            <div class="version-item">
              <div class="version-item-header">
                <span class="version-number">v{{ ver.versionNumber }}</span>
                <a-tag v-if="ver.versionNumber === currentAnnouncement.currentVersion" color="blue">当前</a-tag>
                <span class="version-time">{{ formatDateTime(ver.createdAt) }}</span>
              </div>
              <div class="version-item-meta">
                <span>修订人: {{ ver.reviserName || '系统' }}</span>
                <span v-if="ver.revisionNote" class="revision-note">「{{ ver.revisionNote }}」</span>
              </div>
              <div class="version-item-actions">
                <a-button type="link" size="small" @click="viewVersion(ver)">查看</a-button>
                <a-button v-if="ver.versionNumber < (currentAnnouncement.currentVersion || 999)" type="link" size="small" @click="openVersionCompare(ver)">与当前版对比</a-button>
              </div>
            </div>
          </a-timeline-item>
        </a-timeline>
      </div>
      <a-empty v-else description="暂无版本历史" />
    </a-modal>

    <a-modal v-model:open="showVersionViewModal" :title="'版本详情 - v' + viewingVersion.versionNumber" :footer="null" width="800px" :destroyOnClose="true">
      <div class="version-view-content">
        <div class="version-view-meta">
          <span>修订人: {{ viewingVersion.reviserName || '系统' }}</span>
          <span>修订时间: {{ formatDateTime(viewingVersion.createdAt) }}</span>
          <span v-if="viewingVersion.revisionNote">修订说明: {{ viewingVersion.revisionNote }}</span>
        </div>
        <a-divider />
        <div class="version-view-body" v-html="viewingVersion.content"></div>
      </div>
    </a-modal>

    <a-modal v-model:open="showVersionCompareModal" title="版本对比" :footer="null" width="1100px" :destroyOnClose="true">
      <div class="version-compare">
        <a-row :gutter="16">
          <a-col :span="12">
            <div class="compare-panel">
              <div class="compare-panel-header">
                <a-tag color="orange">v{{ compareOldVersion.versionNumber }}</a-tag>
                <span class="compare-time">{{ formatDateTime(compareOldVersion.createdAt) }}</span>
              </div>
              <div class="compare-body" v-html="compareOldVersion.content"></div>
            </div>
          </a-col>
          <a-col :span="12">
            <div class="compare-panel compare-panel-current">
              <div class="compare-panel-header">
                <a-tag color="blue">v{{ compareCurrentVersion.versionNumber }} (当前)</a-tag>
                <span class="compare-time">{{ formatDateTime(compareCurrentVersion.createdAt) }}</span>
              </div>
              <div class="compare-body" v-html="getDiffHtml(compareOldVersion.content, compareCurrentVersion.content)"></div>
            </div>
          </a-col>
        </a-row>
      </div>
    </a-modal>

    <a-modal v-model:open="showReminderModal" title="催办通知" :footer="null" width="500px" :destroyOnClose="true">
      <a-form layout="vertical">
        <a-form-item label="催办方式">
          <a-radio-group v-model:value="reminderType">
            <a-radio value="department">按部门</a-radio>
            <a-radio value="all_unread">所有未阅</a-radio>
          </a-radio-group>
        </a-form-item>
        <a-form-item v-if="reminderType === 'department'" label="选择部门">
          <a-select v-model:value="reminderDepartmentIds" mode="multiple" placeholder="请选择需要催办的部门" style="width: 100%">
            <a-select-option v-for="dept in flatDepartments" :key="dept.id" :value="dept.id">{{ dept.name }}</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="催办内容">
          <a-textarea v-model:value="reminderMessage" placeholder="请输入催办说明（可选）" :rows="3" />
        </a-form-item>
      </a-form>
      <div class="modal-footer">
        <a-button @click="showReminderModal = false">取消</a-button>
        <a-button type="primary" @click="sendReminder" :loading="reminderSending">发送催办</a-button>
      </div>
    </a-modal>

    <a-modal v-model:open="showCommentsModal" title="评论管理" :footer="null" width="750px" :destroyOnClose="true">
      <div class="comments-toolbar">
        <a-select v-model:value="commentSortBy" style="width: 120px" @change="fetchComments">
          <a-select-option value="latest">最新优先</a-select-option>
          <a-select-option value="oldest">最早优先</a-select-option>
        </a-select>
      </div>
      <a-list :data-source="commentsList" :loading="commentsLoading" size="small">
        <template #renderItem="{ item }">
          <a-list-item>
            <a-list-item-meta>
              <template #title>
                <div class="comment-header">
                  <span class="comment-author">{{ item.employeeName }}</span>
                  <span class="comment-time">{{ formatDateTime(item.createdAt) }}</span>
                  <a-tag v-if="item.isOfficial" color="blue">官方</a-tag>
                </div>
              </template>
              <template #description>
                <div class="comment-body">{{ item.content }}</div>
                <div class="comment-actions">
                  <a-button type="link" size="small" @click="replyToComment(item)"><MessageOutlined /> 官方回复</a-button>
                  <a-button type="link" size="small" danger @click="deleteComment(item)"><DeleteOutlined /> 删除</a-button>
                </div>
                <div v-if="item.replies && item.replies.length > 0" class="comment-replies">
                  <div v-for="reply in item.replies" :key="reply.id" class="reply-item">
                    <a-tag color="blue" size="small">官方回复</a-tag>
                    <span class="reply-content">{{ reply.content }}</span>
                    <span class="reply-time">{{ formatDateTime(reply.createdAt) }}</span>
                  </div>
                </div>
              </template>
            </a-list-item-meta>
          </a-list-item>
        </template>
      </a-list>
      <a-empty v-if="commentsList.length === 0 && !commentsLoading" description="暂无评论" />
      <a-modal v-model:open="showReplyModal" title="官方回复" :footer="null" width="450px" :destroyOnClose="true">
        <a-form layout="vertical">
          <a-form-item label="回复内容" required><a-textarea v-model:value="replyContent" placeholder="请输入官方回复内容" :rows="3" /></a-form-item>
        </a-form>
        <div class="modal-footer">
          <a-button @click="showReplyModal = false">取消</a-button>
          <a-button type="primary" @click="submitReply" :loading="replySubmitting">发布回复</a-button>
        </div>
      </a-modal>
      <a-modal v-model:open="showDeleteCommentModal" title="删除评论" :footer="null" width="400px" :destroyOnClose="true">
        <a-form layout="vertical">
          <a-form-item label="删除原因" required><a-textarea v-model:value="deleteCommentReason" placeholder="请输入删除原因" :rows="2" /></a-form-item>
        </a-form>
        <div class="modal-footer">
          <a-button @click="showDeleteCommentModal = false">取消</a-button>
          <a-button type="primary" danger @click="confirmDeleteComment" :loading="deleteCommentSubmitting">确认删除</a-button>
        </div>
      </a-modal>
    </a-modal>

    <a-modal v-model:open="showInfluenceModal" title="影响力报告" :footer="null" width="900px" :destroyOnClose="true">
      <div v-if="influenceData" class="influence-content">
        <a-row :gutter="16">
          <a-col :span="6"><div class="influence-stat-card"><p class="influence-stat-value">{{ influenceData.totalAnnouncements || 0 }}</p><p class="influence-stat-label">总发布数</p></div></a-col>
          <a-col :span="6"><div class="influence-stat-card"><p class="influence-stat-value">{{ influenceData.avgReadRate || '0%' }}</p><p class="influence-stat-label">平均阅读率</p></div></a-col>
          <a-col :span="6"><div class="influence-stat-card"><p class="influence-stat-value">{{ influenceData.totalReads || 0 }}</p><p class="influence-stat-label">总阅读量</p></div></a-col>
          <a-col :span="6"><div class="influence-stat-card"><p class="influence-stat-value">{{ influenceData.totalComments || 0 }}</p><p class="influence-stat-label">总评论数</p></div></a-col>
        </a-row>
        <div v-if="influenceData.topAnnouncements" style="margin-top: 16px">
          <a-card title="热门信息 TOP 5" size="small" :bordered="false">
            <a-table :columns="influenceColumns" :data-source="influenceData.topAnnouncements" :pagination="false" row-key="id" size="small">
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'readRate'">
                  <a-progress :percent="parseFloat(record.readRate)" size="small" :stroke-color="getProgressColor(parseFloat(record.readRate))" />
                </template>
              </template>
            </a-table>
          </a-card>
        </div>
      </div>
      <a-empty v-else description="暂无影响力数据" />
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, onBeforeUnmount, watch } from 'vue'
import { message, Modal } from 'ant-design-vue'
import {
  FileTextOutlined, ExclamationCircleOutlined, PushpinOutlined, EditOutlined,
  PlusOutlined, SettingOutlined, BoldOutlined, ItalicOutlined, UnderlineOutlined,
  UnorderedListOutlined, OrderedListOutlined, UploadOutlined, UserOutlined,
  ClockCircleOutlined, FolderOutlined, FileOutlined, CheckCircleOutlined,
  CloseCircleOutlined, FieldTimeOutlined, BellOutlined, HistoryOutlined,
  TrophyOutlined, MessageOutlined, DeleteOutlined
} from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import * as echarts from 'echarts'
import {
  getCategories, createCategory, updateCategory, deleteCategory as apiDeleteCategory,
  getAnnouncements, getMyAnnouncements, getAnnouncementDetail,
  createAnnouncement as apiCreateAnnouncement, updateAnnouncement as apiUpdateAnnouncement,
  withdrawAnnouncement as apiWithdrawAnnouncement, deleteAnnouncement as apiDeleteAnnouncement,
  getAnnouncementStatistics, uploadAnnouncementAttachment, getAdminComments,
  addAdminComment, deleteAdminComment, getAnnouncementAnalytics,
  getInfluenceReport, sendBatchReminder, getAdminVersionHistory, getAdminVersion
} from '@/api/adminAnnouncement'
import { getDepartmentTree } from '@/api/department'
import { getEmployeeList } from '@/api/employee'

const SHOW_PARENT = 'SHOW_PARENT'

const activeTab = ref('list')
const loading = ref(false)
const categories = ref([])
const statistics = ref({})
const searchKeyword = ref('')
const filterCategoryId = ref(null)
const filterImportance = ref(null)
const filterPublishStatus = ref(null)
const announcementList = ref([])
const announcementPagination = reactive({ current: 1, pageSize: 10, total: 0 })
const myAnnouncementList = ref([])
const myAnnouncementPagination = reactive({ current: 1, pageSize: 10, total: 0 })

const showFormModal = ref(false)
const showCategoryModal = ref(false)
const showCategoryFormModal = ref(false)
const showStatisticsModal = ref(false)
const showDetailModal = ref(false)
const showVersionHistoryModal = ref(false)
const showVersionViewModal = ref(false)
const showVersionCompareModal = ref(false)
const showReminderModal = ref(false)
const showCommentsModal = ref(false)
const showReplyModal = ref(false)
const showDeleteCommentModal = ref(false)
const showInfluenceModal = ref(false)
const isEdit = ref(false)
const isCategoryEdit = ref(false)
const submitting = ref(false)
const categoryLoading = ref(false)
const categorySubmitting = ref(false)
const departmentTree = ref([])
const employeeList = ref([])
const statisticsData = ref(null)
const detailData = ref(null)
const editorRef = ref(null)
const isScheduledPublish = ref(false)
const statisticsTab = ref('overview')

const formData = reactive({
  id: null, title: '', categoryId: null, content: '', importance: 1,
  isTop: 0, isForceConfirm: 0, publishDate: null, expiryDate: null,
  publishStatus: 0, scheduledPublishTime: null, revisionNote: '', targets: []
})

const isTopChecked = ref(false)
const isForceConfirmChecked = ref(false)
const targetType = ref(1)
const selectedDepartmentIds = ref([])
const selectedEmployeeIds = ref([])
const attachmentList = ref([])

const categoryForm = reactive({ id: null, categoryName: '', categoryCode: '', sortOrder: 0, status: 1 })
const categoryStatusChecked = ref(true)

const versionHistory = ref([])
const currentAnnouncement = ref({})
const viewingVersion = ref({})
const compareOldVersion = ref({})
const compareCurrentVersion = ref({})

const analyticsData = ref(null)
const deptChartRef = ref(null)
const trendChartRef = ref(null)
const durationChartRef = ref(null)
const versionChartRef = ref(null)
let deptChartInstance = null
let trendChartInstance = null
let durationChartInstance = null
let versionChartInstance = null

const reminderType = ref('all_unread')
const reminderDepartmentIds = ref([])
const reminderMessage = ref('')
const reminderSending = ref(false)
const flatDepartments = ref([])

const commentsList = ref([])
const commentsLoading = ref(false)
const commentSortBy = ref('latest')
const currentCommentAnnouncementId = ref(null)
const replyContent = ref('')
const replySubmitting = ref(false)
const replyingToComment = ref(null)
const deleteCommentReason = ref('')
const deleteCommentSubmitting = ref(false)
const deletingCommentId = ref(null)

const influenceData = ref(null)

const announcementColumns = [
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '类别', dataIndex: 'categoryName', key: 'categoryName', width: 100 },
  { title: '重要程度', key: 'importance', width: 90 },
  { title: '发布状态', key: 'publishStatus', width: 140 },
  { title: '版本', key: 'version', width: 70 },
  { title: '发布时间', dataIndex: 'publishTime', key: 'publishTime', width: 150, customRender: ({ text }) => text ? formatDateTime(text) : '-' },
  { title: '操作', key: 'action', width: 240, fixed: 'right' }
]

const myAnnouncementColumns = [
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '类别', dataIndex: 'categoryName', key: 'categoryName', width: 100 },
  { title: '重要程度', key: 'importance', width: 90 },
  { title: '发布状态', key: 'publishStatus', width: 140 },
  { title: '版本', key: 'version', width: 70 },
  { title: '创建时间', dataIndex: 'createdAt', key: 'createdAt', width: 150, customRender: ({ text }) => formatDateTime(text) },
  { title: '操作', key: 'action', width: 200, fixed: 'right' }
]

const categoryColumns = [
  { title: '类别名称', dataIndex: 'categoryName', key: 'categoryName' },
  { title: '类别编码', dataIndex: 'categoryCode', key: 'categoryCode', width: 120 },
  { title: '排序', dataIndex: 'sortOrder', key: 'sortOrder', width: 80 },
  { title: '状态', key: 'status', width: 80 },
  { title: '操作', key: 'action', width: 120 }
]

const influenceColumns = [
  { title: '标题', dataIndex: 'title', key: 'title', ellipsis: true },
  { title: '阅读率', key: 'readRate', width: 200 },
  { title: '阅读量', dataIndex: 'readCount', key: 'readCount', width: 90 },
  { title: '评论数', dataIndex: 'commentCount', key: 'commentCount', width: 90 }
]

const getImportanceColor = (v) => ({ 1: 'default', 2: 'blue', 3: 'red', 4: '#ff0000' }[v] || 'default')
const getImportanceText = (v) => ({ 1: '常规', 2: '关注', 3: '紧急', 4: '特急' }[v] || '未知')
const getPublishStatusColor = (v) => ({ 0: 'gold', 1: 'green', 2: 'default', 3: 'cyan' }[v] || 'default')
const getPublishStatusText = (v) => ({ 0: '待发布', 1: '已发布', 2: '已撤回', 3: '定时中' }[v] || '未知')
const getProgressColor = (p) => p >= 90 ? '#52c41a' : p >= 70 ? '#1890ff' : p >= 50 ? '#faad14' : '#ff4d4f'
const formatDateTime = (d) => d ? dayjs(d).format('YYYY-MM-DD HH:mm') : '-'

const formatFileSize = (bytes) => {
  if (!bytes) return ''
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

const getAttachmentUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  return url.startsWith('/') ? url : '/' + url
}

const parseAttachments = (a) => { try { return a ? JSON.parse(a) : [] } catch { return [] } }
const disablePastDate = (c) => c && c < dayjs().startOf('minute')

const flattenDepartments = (tree, r = []) => {
  for (const n of tree) { r.push({ id: n.id, name: n.name }); if (n.children) flattenDepartments(n.children, r) }
  return r
}

const stripHtml = (html) => {
  const t = document.createElement('div'); t.innerHTML = html || ''; return t.textContent || t.innerText || ''
}

const getDiffHtml = (oldC, newC) => {
  if (!newC) return ''; if (!oldC) return newC
  const ow = stripHtml(oldC).split(/(\s+)/), nw = stripHtml(newC).split(/(\s+)/)
  const r = []; let oi = 0, ni = 0
  while (oi < ow.length || ni < nw.length) {
    if (oi < ow.length && ni < nw.length && ow[oi] === nw[ni]) { r.push(nw[ni]); oi++; ni++ }
    else if (ni < nw.length) { r.push(`<span style="background:#e6fffb;color:#13c2c2;padding:0 2px;border-radius:2px">${nw[ni]}</span>`); ni++ }
    else { oi++ }
  }
  return `<span>${r.join('')}</span>`
}

const fetchCategories = async () => { try { const r = await getCategories(); categories.value = r.data } catch {} }
const fetchStatistics = async () => {
  try {
    const r = await getAnnouncements({ pageNum: 1, pageSize: 100 }); const l = r.data.records || []
    statistics.value = {
      publishedCount: l.filter(a => a.publishStatus === 1).length,
      importantCount: l.filter(a => a.importance >= 2).length,
      topCount: l.filter(a => a.isTop === 1).length,
      scheduledCount: l.filter(a => a.publishStatus === 3).length
    }
  } catch {}
}

const fetchAnnouncementList = async () => {
  loading.value = true
  try {
    const r = await getAnnouncements({
      pageNum: announcementPagination.current, pageSize: announcementPagination.pageSize,
      categoryId: filterCategoryId.value, importance: filterImportance.value,
      publishStatus: filterPublishStatus.value, keyword: searchKeyword.value
    })
    announcementList.value = r.data.records || []; announcementPagination.total = r.data.total || 0
  } catch {} finally { loading.value = false }
}

const fetchMyAnnouncementList = async () => {
  loading.value = true
  try {
    const r = await getMyAnnouncements({ pageNum: myAnnouncementPagination.current, pageSize: myAnnouncementPagination.pageSize })
    myAnnouncementList.value = r.data.records || []; myAnnouncementPagination.total = r.data.total || 0
  } catch {} finally { loading.value = false }
}

const fetchDepartments = async () => {
  try { const r = await getDepartmentTree(); departmentTree.value = r.data; flatDepartments.value = flattenDepartments(r.data || []) } catch {}
}

const fetchEmployees = async () => {
  try { const r = await getEmployeeList({ pageNum: 1, pageSize: 1000 }); employeeList.value = r.data.records || [] } catch {}
}

const handleTableChange = (p) => { announcementPagination.current = p.current; announcementPagination.pageSize = p.pageSize; fetchAnnouncementList() }
const handleMyTableChange = (p) => { myAnnouncementPagination.current = p.current; myAnnouncementPagination.pageSize = p.pageSize; fetchMyAnnouncementList() }
const handleScheduledChange = () => { formData.scheduledPublishTime = null }

const openCreateModal = () => {
  isEdit.value = false; resetFormFields(); fetchDepartments(); fetchEmployees(); showFormModal.value = true
}

const editAnnouncement = async (record) => {
  isEdit.value = true
  try {
    const res = await getAnnouncementDetail(record.id); const data = res.data
    Object.assign(formData, {
      id: data.id, title: data.title, categoryId: data.categoryId,
      content: data.content || '', importance: data.importance,
      isTop: data.isTop, isForceConfirm: data.isForceConfirm,
      publishDate: data.publishDate ? dayjs(data.publishDate) : null,
      expiryDate: data.expiryDate ? dayjs(data.expiryDate) : null,
      publishStatus: data.publishStatus,
      scheduledPublishTime: data.scheduledPublishTime ? dayjs(data.scheduledPublishTime) : null,
      revisionNote: '', targets: []
    })
    isTopChecked.value = data.isTop === 1
    isForceConfirmChecked.value = data.isForceConfirm === 1
    isScheduledPublish.value = data.publishStatus === 3 && !!data.scheduledPublishTime
    if (data.targets?.length > 0) {
      const ft = data.targets[0]; targetType.value = ft.targetType
      if (ft.targetType === 2) selectedDepartmentIds.value = data.targets.map(t => t.targetId)
      else if (ft.targetType === 3) selectedEmployeeIds.value = data.targets.map(t => t.targetId)
    }
    if (data.attachments) { try { const atts = JSON.parse(data.attachments); attachmentList.value = atts.map((a, i) => ({ uid: i, name: a.name, status: 'done', url: a.url, size: a.size })) } catch {} }
    await nextTick(); if (editorRef.value) editorRef.value.innerHTML = data.content || ''
    fetchDepartments(); fetchEmployees(); showFormModal.value = true
  } catch {}
}

const resetFormFields = () => {
  Object.assign(formData, { id: null, title: '', categoryId: null, content: '', importance: 1, isTop: 0, isForceConfirm: 0, publishDate: null, expiryDate: null, publishStatus: 0, scheduledPublishTime: null, revisionNote: '', targets: [] })
  isTopChecked.value = false; isForceConfirmChecked.value = false; isScheduledPublish.value = false
  targetType.value = 1; selectedDepartmentIds.value = []; selectedEmployeeIds.value = []; attachmentList.value = []
  if (editorRef.value) editorRef.value.innerHTML = ''
}

const resetForm = () => { resetFormFields(); showFormModal.value = false }
const handleTopChange = (c) => { formData.isTop = c ? 1 : 0 }
const handleForceConfirmChange = (c) => { formData.isForceConfirm = c ? 1 : 0 }
const handleTargetTypeChange = () => { selectedDepartmentIds.value = []; selectedEmployeeIds.value = [] }
const handleEmployeeSearch = (v) => { if (v) getEmployeeList({ pageNum: 1, pageSize: 1000, keyword: v }).then(r => { employeeList.value = r.data.records || [] }) }
const filterEmployeeOption = (i, o) => o.children.toLowerCase().includes(i.toLowerCase())
const execCommand = (cmd, val = null) => { document.execCommand(cmd, false, val); editorRef.value?.focus() }
const handleFontSize = (v) => execCommand('fontSize', v)
const handleFontColor = (v) => execCommand('foreColor', v)
const handleContentInput = () => { if (editorRef.value) formData.content = editorRef.value.innerHTML }

const beforeUploadAttachment = (file) => {
  const allowed = ['application/pdf', 'application/msword', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document', 'application/vnd.ms-excel', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', 'application/vnd.ms-powerpoint', 'application/vnd.openxmlformats-officedocument.presentationml.presentation', 'image/jpeg', 'image/jpg', 'image/png']
  if (!allowed.includes(file.type) && !/\.(pdf|doc|docx|xls|xlsx|ppt|pptx|jpg|jpeg|png)$/i.test(file.name)) { message.error('仅支持 PDF、Office文件、图片格式'); return false }
  if (file.size / 1024 / 1024 >= 20) { message.error('文件大小不能超过 20MB'); return false }
  return true
}

const handleUploadAttachment = async ({ file, onSuccess, onError, onProgress }) => {
  try {
    const res = await uploadAnnouncementAttachment(file, p => { if (onProgress) onProgress({ percent: p }) })
    if (res.data.code === 200) { onSuccess({ url: res.data.data.url, name: res.data.data.name, size: res.data.data.size }); message.success(`${file.name} 上传成功`) }
    else { onError(new Error(res.data.message || '上传失败')); message.error(res.data.message || '上传失败') }
  } catch (e) { onError(e); message.error(e.response?.data?.message || '上传失败') }
}

const buildTargets = () => {
  const t = []
  if (targetType.value === 1) t.push({ targetType: 1, targetId: null, targetName: '全公司' })
  else if (targetType.value === 2) selectedDepartmentIds.value.forEach(id => { const d = findDepartment(departmentTree.value, id); t.push({ targetType: 2, targetId: id, targetName: d?.name || '' }) })
  else if (targetType.value === 3) selectedEmployeeIds.value.forEach(id => { const e = employeeList.value.find(x => x.id === id); t.push({ targetType: 3, targetId: id, targetName: e?.name || '' }) })
  return t
}

const findDepartment = (tree, id) => {
  for (const n of tree) { if (n.id === id) return n; if (n.children) { const f = findDepartment(n.children, id); if (f) return f } }
  return null
}

const formatSubmitData = (d) => {
  const s = { ...d }
  if (s.publishDate?.format) s.publishDate = s.publishDate.format('YYYY-MM-DD')
  if (s.expiryDate?.format) s.expiryDate = s.expiryDate.format('YYYY-MM-DD')
  if (s.scheduledPublishTime?.format) s.scheduledPublishTime = s.scheduledPublishTime.format('YYYY-MM-DD HH:mm:ss')
  return s
}

const buildAttachments = () => JSON.stringify(attachmentList.value.map(f => ({ name: f.name, url: f.url || f.response?.url, size: f.size })))

const saveAsDraft = async () => {
  if (!formData.title) { message.warning('请输入标题'); return }
  if (!formData.categoryId) { message.warning('请选择类别'); return }
  submitting.value = true
  try {
    const data = formatSubmitData({ ...formData, publishStatus: 0, targets: buildTargets(), attachments: buildAttachments() })
    if (isEdit.value) await apiUpdateAnnouncement(data); else await apiCreateAnnouncement(data)
    message.success('草稿保存成功'); resetForm(); fetchAnnouncementList(); fetchStatistics()
  } catch {} finally { submitting.value = false }
}

const publishAnnouncement = async () => {
  if (!formData.title) { message.warning('请输入标题'); return }
  if (!formData.categoryId) { message.warning('请选择类别'); return }
  if (targetType.value === 2 && !selectedDepartmentIds.value.length) { message.warning('请选择接收部门'); return }
  if (targetType.value === 3 && !selectedEmployeeIds.value.length) { message.warning('请选择接收人员'); return }
  submitting.value = true
  try {
    const data = formatSubmitData({ ...formData, publishStatus: 1, scheduledPublishTime: null, targets: buildTargets(), attachments: buildAttachments() })
    if (isEdit.value) await apiUpdateAnnouncement(data); else await apiCreateAnnouncement(data)
    message.success('发布成功'); resetForm(); fetchAnnouncementList(); fetchStatistics()
  } catch (e) { message.error(e.response?.data?.message || '发布失败') } finally { submitting.value = false }
}

const scheduledPublish = async () => {
  if (!formData.title) { message.warning('请输入标题'); return }
  if (!formData.categoryId) { message.warning('请选择类别'); return }
  if (!formData.scheduledPublishTime) { message.warning('请选择定时发布时间'); return }
  if (targetType.value === 2 && !selectedDepartmentIds.value.length) { message.warning('请选择接收部门'); return }
  if (targetType.value === 3 && !selectedEmployeeIds.value.length) { message.warning('请选择接收人员'); return }
  submitting.value = true
  try {
    const data = formatSubmitData({ ...formData, publishStatus: 3, targets: buildTargets(), attachments: buildAttachments() })
    if (isEdit.value) await apiUpdateAnnouncement(data); else await apiCreateAnnouncement(data)
    message.success('定时发布设置成功'); resetForm(); fetchAnnouncementList(); fetchStatistics()
  } catch (e) { message.error(e.response?.data?.message || '定时发布设置失败') } finally { submitting.value = false }
}

const withdrawAnnouncement = (record) => {
  Modal.confirm({ title: '确认撤回', content: '确定要撤回该信息吗？撤回后状态将变为待发布。', okText: '确认', cancelText: '取消',
    onOk: async () => { try { await apiWithdrawAnnouncement(record.id); message.success('撤回成功'); fetchAnnouncementList(); fetchMyAnnouncementList(); fetchStatistics() } catch {} }
  })
}

const deleteAnnouncement = (record) => {
  Modal.confirm({ title: '确认删除', content: '确定要删除该信息吗？此操作不可恢复。', okText: '确认', cancelText: '取消', okType: 'danger',
    onOk: async () => { try { await apiDeleteAnnouncement(record.id); message.success('删除成功'); fetchAnnouncementList(); fetchMyAnnouncementList(); fetchStatistics() } catch {} }
  })
}

const viewStatistics = async (record) => {
  try {
    const res = await getAnnouncementStatistics(record.id)
    statisticsData.value = res.data; currentAnnouncement.value = record; statisticsTab.value = 'overview'
    showStatisticsModal.value = true
    try { const ar = await getAnnouncementAnalytics(record.id); analyticsData.value = ar.data; await nextTick(); renderCharts() } catch { analyticsData.value = null }
  } catch {}
}

const viewDetail = async (record) => {
  try { const r = await getAnnouncementDetail(record.id); detailData.value = r.data; showDetailModal.value = true } catch {}
}

const renderCharts = () => { if (!analyticsData.value) return; nextTick(() => { renderDeptChart(); renderTrendChart(); renderDurationChart(); renderVersionChart() }) }

const disposeCharts = () => {
  deptChartInstance?.dispose(); trendChartInstance?.dispose(); durationChartInstance?.dispose(); versionChartInstance?.dispose()
  deptChartInstance = null; trendChartInstance = null; durationChartInstance = null; versionChartInstance = null
}

const renderDeptChart = () => {
  if (!deptChartRef.value || !analyticsData.value?.deptEfficiencyList) return
  if (deptChartInstance) deptChartInstance.dispose()
  deptChartInstance = echarts.init(deptChartRef.value)
  const ds = analyticsData.value.deptEfficiencyList || []
  deptChartInstance.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 60, right: 20, top: 20, bottom: 40 },
    xAxis: { type: 'category', data: ds.map(d => d.departmentName), axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
    series: [{ type: 'bar', data: ds.map(d => ({ value: parseFloat(d.readRate), itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#667eea' }, { offset: 1, color: '#764ba2' }]) } })), barWidth: '40%' }]
  })
}

const renderTrendChart = () => {
  if (!trendChartRef.value || !analyticsData.value?.readTrendList) return
  if (trendChartInstance) trendChartInstance.dispose()
  trendChartInstance = echarts.init(trendChartRef.value)
  const ts = analyticsData.value.readTrendList || []
  trendChartInstance.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 20, bottom: 40 },
    xAxis: { type: 'category', data: ts.map(t => t.statTime), boundaryGap: false },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ name: '累计阅读', type: 'line', data: ts.map(t => t.cumulativeReadCount), smooth: true,
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(102,126,234,0.3)' }, { offset: 1, color: 'rgba(102,126,234,0.02)' }]) },
      lineStyle: { color: '#667eea', width: 2 }, itemStyle: { color: '#667eea' } },
      { name: '累计确认', type: 'line', data: ts.map(t => t.cumulativeConfirmCount), smooth: true,
      lineStyle: { color: '#52c41a', width: 2 }, itemStyle: { color: '#52c41a' } }]
  })
}

const renderDurationChart = () => {
  if (!durationChartRef.value || !analyticsData.value) return
  if (durationChartInstance) durationChartInstance.dispose()
  durationChartInstance = echarts.init(durationChartRef.value)
  const d = analyticsData.value
  durationChartInstance.setOption({
    tooltip: { trigger: 'axis' }, legend: { data: ['平均阅读时长(秒)', '字数'], top: 0 },
    grid: { left: 60, right: 60, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: ['本公告'] },
    yAxis: [{ type: 'value', name: '时长(秒)', position: 'left' }, { type: 'value', name: '字数', position: 'right' }],
    series: [
      { name: '平均阅读时长(秒)', type: 'bar', data: [d.avgReadDuration || 0], barWidth: '30%', itemStyle: { color: '#667eea' } },
      { name: '字数', type: 'bar', data: [d.wordCount || 0], yAxisIndex: 1, barWidth: '30%', itemStyle: { color: '#f5576c' } }
    ]
  })
}

const renderVersionChart = () => {
  if (!versionChartRef.value || !analyticsData.value?.versionReadAnalysis) return
  if (versionChartInstance) versionChartInstance.dispose()
  versionChartInstance = echarts.init(versionChartRef.value)
  const vs = analyticsData.value.versionReadAnalysis || []
  versionChartInstance.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 50, right: 20, top: 20, bottom: 40 },
    xAxis: { type: 'category', data: vs.map(v => 'v' + v.versionNumber) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'bar', data: vs.map(v => v.readCount), barWidth: '40%', itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#4facfe' }, { offset: 1, color: '#00f2fe' }]) } }]
  })
}

const openVersionHistory = async (record) => {
  currentAnnouncement.value = record
  try { const r = await getAdminVersionHistory(record.id); versionHistory.value = r.data || [] } catch { versionHistory.value = [] }
  showVersionHistoryModal.value = true
}

const viewVersion = async (ver) => {
  try { const r = await getAdminVersion(currentAnnouncement.value.id, ver.versionNumber); viewingVersion.value = r.data || ver } catch { viewingVersion.value = ver }
  showVersionViewModal.value = true
}

const openVersionCompare = async (ver) => {
  try {
    const oldRes = await getAdminVersion(currentAnnouncement.value.id, ver.versionNumber)
    compareOldVersion.value = oldRes.data || ver
    const curVer = currentAnnouncement.value.currentVersion
    if (curVer) {
      const curRes = await getAdminVersion(currentAnnouncement.value.id, curVer)
      if (curRes.data) {
        compareCurrentVersion.value = curRes.data
      } else {
        compareCurrentVersion.value = { versionNumber: curVer, content: currentAnnouncement.value.content, title: currentAnnouncement.value.title, createdAt: currentAnnouncement.value.updatedAt || currentAnnouncement.value.createdAt }
      }
    } else {
      compareCurrentVersion.value = { versionNumber: 1, content: currentAnnouncement.value.content, title: currentAnnouncement.value.title, createdAt: currentAnnouncement.value.createdAt }
    }
  } catch { compareOldVersion.value = ver; compareCurrentVersion.value = { versionNumber: currentAnnouncement.value.currentVersion || 1, content: currentAnnouncement.value.content, title: currentAnnouncement.value.title } }
  showVersionCompareModal.value = true
}

const openReminderModal = () => {
  reminderType.value = 'all_unread'; reminderDepartmentIds.value = []; reminderMessage.value = ''
  showReminderModal.value = true
}

const sendReminder = async () => {
  if (reminderType.value === 'department' && !reminderDepartmentIds.value.length) { message.warning('请选择催办部门'); return }
  reminderSending.value = true
  try {
    await sendBatchReminder({
      announcementId: currentAnnouncement.value.id,
      type: reminderType.value,
      departmentIds: reminderType.value === 'department' ? reminderDepartmentIds.value : [],
      message: reminderMessage.value
    })
    message.success('催办通知已发送'); showReminderModal.value = false
  } catch { message.error('催办发送失败') } finally { reminderSending.value = false }
}

const openCommentsModal = async (record) => {
  currentCommentAnnouncementId.value = record.id
  commentsList.value = []; commentSortBy.value = 'latest'
  showCommentsModal.value = true; await fetchComments()
}

const fetchComments = async () => {
  commentsLoading.value = true
  try { const r = await getAdminComments(currentCommentAnnouncementId.value, commentSortBy.value); commentsList.value = r.data || [] }
  catch { commentsList.value = [] } finally { commentsLoading.value = false }
}

const replyToComment = (item) => {
  replyingToComment.value = item; replyContent.value = ''; showReplyModal.value = true
}

const submitReply = async () => {
  if (!replyContent.value) { message.warning('请输入回复内容'); return }
  replySubmitting.value = true
  try {
    await addAdminComment(currentCommentAnnouncementId.value, { content: replyContent.value, parentId: replyingToComment.value.id, isOfficial: true })
    message.success('回复成功'); showReplyModal.value = false; await fetchComments()
  } catch { message.error('回复失败') } finally { replySubmitting.value = false }
}

const deleteComment = (item) => {
  deletingCommentId.value = item.id; deleteCommentReason.value = ''; showDeleteCommentModal.value = true
}

const confirmDeleteComment = async () => {
  if (!deleteCommentReason.value) { message.warning('请输入删除原因'); return }
  deleteCommentSubmitting.value = true
  try {
    await deleteAdminComment(deletingCommentId.value, deleteCommentReason.value)
    message.success('评论已删除'); showDeleteCommentModal.value = false; await fetchComments()
  } catch { message.error('删除失败') } finally { deleteCommentSubmitting.value = false }
}

const openInfluenceReport = async () => {
  try { const r = await getInfluenceReport(); influenceData.value = r.data } catch { influenceData.value = null }
  showInfluenceModal.value = true
}

const openCategoryForm = () => {
  isCategoryEdit.value = false
  Object.assign(categoryForm, { id: null, categoryName: '', categoryCode: '', sortOrder: 0, status: 1 })
  categoryStatusChecked.value = true; showCategoryFormModal.value = true
}

const editCategory = (record) => {
  isCategoryEdit.value = true
  Object.assign(categoryForm, { id: record.id, categoryName: record.categoryName, categoryCode: record.categoryCode, sortOrder: record.sortOrder, status: record.status })
  categoryStatusChecked.value = record.status === 1; showCategoryFormModal.value = true
}

const saveCategory = async () => {
  if (!categoryForm.categoryName) { message.warning('请输入类别名称'); return }
  if (!categoryForm.categoryCode) { message.warning('请输入类别编码'); return }
  categorySubmitting.value = true
  try {
    categoryForm.status = categoryStatusChecked.value ? 1 : 0
    if (isCategoryEdit.value) await updateCategory(categoryForm); else await createCategory(categoryForm)
    message.success('保存成功'); showCategoryFormModal.value = false; fetchCategories()
  } catch {} finally { categorySubmitting.value = false }
}

const deleteCategory = (record) => {
  Modal.confirm({
    title: '确认删除', content: `确定要删除类别「${record.categoryName}」吗？`, okText: '确认', cancelText: '取消', okType: 'danger',
    onOk: async () => { try { await apiDeleteCategory(record.id); message.success('删除成功'); fetchCategories() } catch {} }
  })
}

onBeforeUnmount(() => { disposeCharts() })

onMounted(() => {
  fetchCategories()
  fetchStatistics()
  fetchAnnouncementList()
})

watch(activeTab, (val) => {
  if (val === 'my') fetchMyAnnouncementList()
})
</script>

<style scoped>
.admin-announcements-container {
}

.main-content {
  padding: 0;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.stat-published {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-important {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-top {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-draft {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-info .stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

.stat-info .stat-label {
  font-size: 13px;
  color: #999;
  margin: 4px 0 0;
}

.content-card {
  border-radius: 12px;
}

.tab-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}

.title-cell {
  display: flex;
  align-items: center;
  gap: 4px;
}

.top-icon {
  color: #faad14;
}

.title-text {
  cursor: pointer;
  color: #1890ff;
}

.title-text:hover {
  text-decoration: underline;
}

.scheduled-time {
  font-size: 12px;
  color: #13c2c2;
  margin-top: 2px;
}

.form-tip {
  margin-left: 8px;
  font-size: 12px;
  color: #999;
}

.target-selector {
  margin-top: 12px;
}

.rich-editor-wrapper {
  border: 1px solid #d9d9d9;
  border-radius: 6px;
  overflow: hidden;
}

.editor-toolbar {
  padding: 8px 12px;
  background: #fafafa;
  border-bottom: 1px solid #d9d9d9;
}

.editor-content {
  min-height: 300px;
  padding: 12px;
  outline: none;
}

.editor-content:empty:before {
  content: attr(placeholder);
  color: #bfbfbf;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.category-toolbar {
  margin-bottom: 16px;
}

.statistics-content .statistics-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.statistics-content .statistics-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
}

.statistics-overview {
  margin-bottom: 24px;
}

.overview-card {
  text-align: center;
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
}

.overview-card .overview-value {
  font-size: 28px;
  font-weight: 600;
  color: #667eea;
  margin: 0 0 4px;
}

.overview-card .overview-label {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.statistics-progress {
  margin-bottom: 24px;
}

.statistics-progress h4 {
  margin: 0 0 12px;
  font-size: 14px;
  font-weight: 500;
}

.unread-list h4 {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
}

.unread-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.unread-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.dept-tag {
  margin-left: 4px;
  color: #999;
  font-size: 12px;
}

.analytics-content {
  padding: 0;
}

.chart-card {
  border-radius: 8px;
}

.chart-container {
  width: 100%;
  height: 260px;
}

.detail-content .detail-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.detail-content .detail-header h2 {
  margin: 0 0 12px;
  font-size: 20px;
  font-weight: 600;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #666;
}

.detail-body {
  margin-bottom: 24px;
  line-height: 1.8;
}

.detail-attachments h4 {
  margin: 0 0 12px;
  font-size: 14px;
  font-weight: 500;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #fafafa;
  border-radius: 6px;
  text-decoration: none;
  color: #333;
}

.attachment-item:hover {
  background: #f0f0f0;
}

.att-name {
  flex: 1;
}

.att-size {
  color: #999;
  font-size: 12px;
}

.version-timeline {
  padding: 8px 0;
}

.version-item {
  padding: 4px 0;
}

.version-item-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.version-number {
  font-weight: 600;
  font-size: 15px;
  color: #333;
}

.version-time {
  font-size: 12px;
  color: #999;
}

.version-item-meta {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.revision-note {
  color: #1890ff;
  font-style: italic;
}

.version-item-actions {
  display: flex;
  gap: 4px;
}

.version-view-content {
  padding: 0;
}

.version-view-meta {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: #666;
  flex-wrap: wrap;
}

.version-view-body {
  line-height: 1.8;
}

.version-compare {
  padding: 0;
}

.compare-panel {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
}

.compare-panel-current {
  border-color: #1890ff;
}

.compare-panel-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #fafafa;
  border-bottom: 1px solid #f0f0f0;
}

.compare-time {
  font-size: 12px;
  color: #999;
}

.compare-body {
  padding: 16px;
  max-height: 500px;
  overflow-y: auto;
  line-height: 1.8;
  font-size: 14px;
}

.comments-toolbar {
  margin-bottom: 16px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-author {
  font-weight: 500;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-body {
  font-size: 14px;
  line-height: 1.6;
  margin: 4px 0 8px;
}

.comment-actions {
  display: flex;
  gap: 4px;
}

.comment-replies {
  margin-top: 8px;
  padding: 8px 12px;
  background: #f6f8fa;
  border-radius: 6px;
}

.reply-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 4px 0;
  flex-wrap: wrap;
}

.reply-content {
  flex: 1;
  font-size: 13px;
}

.reply-time {
  font-size: 12px;
  color: #999;
}

.influence-content {
  padding: 0;
}

.influence-stat-card {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 8px;
}

.influence-stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #667eea;
  margin: 0 0 4px;
}

.influence-stat-label {
  font-size: 13px;
  color: #666;
  margin: 0;
}

.upload-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 8px;
}

.upload-item-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.upload-item-name {
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}

.upload-item-size {
  font-size: 12px;
  color: #999;
  flex-shrink: 0;
}

.upload-progress {
  width: 200px;
  flex-shrink: 0;
}

.upload-success {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.upload-error {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.error-text {
  color: #ff4d4f;
  font-size: 13px;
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