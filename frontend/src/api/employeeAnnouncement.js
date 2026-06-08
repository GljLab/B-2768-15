import request from '@/utils/request'

export function getCategories() {
  return request({
    url: '/employee/announcements/categories',
    method: 'get'
  })
}

export function getAnnouncements() {
  return request({
    url: '/employee/announcements',
    method: 'get'
  })
}

export function getArchivedAnnouncements() {
  return request({
    url: '/employee/announcements/archived',
    method: 'get'
  })
}

export function getAnnouncementDetail(id) {
  return request({
    url: `/employee/announcements/${id}`,
    method: 'get'
  })
}

export function confirmAnnouncement(id) {
  return request({
    url: `/employee/announcements/${id}/confirm`,
    method: 'post'
  })
}

export function getUnreadCount() {
  return request({
    url: '/employee/announcements/unread-count',
    method: 'get'
  })
}

export function clearAllUnread() {
  return request({
    url: '/employee/announcements/clear-unread',
    method: 'post'
  })
}

export function getUnconfirmedAnnouncements() {
  return request({
    url: '/employee/announcements/unconfirmed',
    method: 'get'
  })
}

export function getComments(announcementId, sortBy = 'latest') {
  return request({
    url: `/employee/announcements/${announcementId}/comments`,
    method: 'get',
    params: { sortBy }
  })
}

export function addComment(announcementId, data) {
  return request({
    url: `/employee/announcements/${announcementId}/comments`,
    method: 'post',
    data
  })
}

export function toggleCommentLike(commentId) {
  return request({
    url: `/employee/announcements/comments/${commentId}/like`,
    method: 'post'
  })
}

export function getHotQA(announcementId) {
  return request({
    url: `/employee/announcements/${announcementId}/hot-qa`,
    method: 'get'
  })
}

export function getVersionHistory(announcementId) {
  return request({
    url: `/announcements/${announcementId}/versions`,
    method: 'get'
  })
}

export function getVersion(announcementId, versionNumber) {
  return request({
    url: `/announcements/${announcementId}/versions/${versionNumber}`,
    method: 'get'
  })
}

export function reportReadDuration(data) {
  return request({
    url: '/employee/announcements/read-duration',
    method: 'post',
    data
  })
}

export function getPendingAnnouncements() {
  return request({
    url: '/employee/announcements/pending',
    method: 'get'
  })
}

export function getSystemMessages() {
  return request({
    url: '/employee/system-messages',
    method: 'get'
  })
}

export function getSystemMessageUnreadCount() {
  return request({
    url: '/employee/system-messages/unread-count',
    method: 'get'
  })
}

export function markMessageRead(id) {
  return request({
    url: `/employee/system-messages/${id}/read`,
    method: 'post'
  })
}

export function markAllMessagesRead() {
  return request({
    url: '/employee/system-messages/read-all',
    method: 'post'
  })
}
