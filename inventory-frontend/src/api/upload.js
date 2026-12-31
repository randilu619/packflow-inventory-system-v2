import request from '@/utils/request'

const BACKEND_BASE_URL = (
  import.meta.env.VITE_BACKEND_URL || 'http://localhost:8082'
).replace(/\/+$/, '')

const DEAD_CDN_HOST = 'wonderdevtest.hk9999z.com'

export function uploadFile(file, uploadConfigId = '') {
  const formData = new FormData()
  formData.append('file', file)
  if (uploadConfigId !== '' && uploadConfigId !== null && uploadConfigId !== undefined) {
    formData.append('upload_config_id', uploadConfigId)
  }

  return request({
    url: `${BACKEND_BASE_URL}/Upload/upload`,
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

export function extractUploadedUrl(res) {
  if (!res) return ''
  if (typeof res === 'string') return res
  if (typeof res.data === 'string') return res.data
  return (
    res?.data?.url ||
    res?.data?.image_url ||
    res?.data?.imageUrl ||
    res?.data?.filepath ||
    res?.url ||
    res?.image_url ||
    res?.imageUrl ||
    ''
  )
}

export function resolveImageUrl(rawUrl, { blockDeadCdn = true } = {}) {
  if (!rawUrl || typeof rawUrl !== 'string') return ''
  const trimmed = rawUrl.trim()
  if (!trimmed) return ''

  if (blockDeadCdn && trimmed.includes(DEAD_CDN_HOST)) {
    return ''
  }

  if (/^https?:\/\//i.test(trimmed)) {
    return trimmed
  }

  return `${BACKEND_BASE_URL}${trimmed.startsWith('/') ? '' : '/'}${trimmed}`
}