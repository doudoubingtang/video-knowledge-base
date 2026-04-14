import request from '@/utils/request'

// 视频列表
export const getVideoList = (page: number = 1, pageSize: number = 10) => {
  return request.get('/video/list', { params: { page, pageSize } })
}

// 视频详情
export const getVideoDetail = (id: number) => {
  return request.get(`/video/${id}`)
}

// 获取上传凭证
export const getUploadToken = (data: any) => {
  return request.post('/video/upload', data)
}

// 确认上传完成
export const confirmUpload = (videoId: number, videoUrl: string, coverUrl?: string) => {
  return request.post('/video/confirm', null, { params: { videoId, videoUrl, coverUrl } })
}

// 删除视频
export const deleteVideo = (id: number) => {
  return request.delete(`/video/${id}`)
}

// AI 分析结果
export const getAnalysisResult = (videoId: number) => {
  return request.get(`/ai/result/${videoId}`)
}

// 触发 AI 分析
export const triggerAnalysis = (videoId: number, videoUrl: string) => {
  return request.post(`/ai/analyze/${videoId}`, null, { params: { videoUrl } })
}
