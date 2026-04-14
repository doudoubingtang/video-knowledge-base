import request from '@/utils/request'

// 获取知识库列表
export const getKnowledgeList = () => {
  return request.get('/knowledge/list')
}

// 创建知识库
export const createKnowledge = (data: any) => {
  return request.post('/knowledge/create', data)
}

// 获取知识库详情
export const getKnowledgeDetail = (kbId: number) => {
  return request.get(`/knowledge/${kbId}`)
}

// 更新知识库
export const updateKnowledge = (kbId: number, data: any) => {
  return request.put(`/knowledge/${kbId}`, data)
}

// 删除知识库
export const deleteKnowledge = (kbId: number) => {
  return request.delete(`/knowledge/${kbId}`)
}

// 获取知识库条目
export const getKnowledgeItems = (kbId: number, page: number = 1, pageSize: number = 10) => {
  return request.get(`/knowledge/${kbId}/items`, { params: { page, pageSize } })
}

// 添加知识条目
export const addKnowledgeItem = (kbId: number, data: any) => {
  return request.post(`/knowledge/${kbId}/item`, data)
}

// 搜索
export const searchKnowledge = (keyword: string, page: number = 1, pageSize: number = 10) => {
  return request.get('/knowledge/search', { params: { keyword, page, pageSize } })
}
