<template>
  <div class="knowledge-container">
    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        新建知识库
      </el-button>
      <el-input
        v-model="keyword"
        placeholder="搜索知识库"
        style="width: 200px"
        clearable
        @keyup.enter="loadKnowledgeList"
      >
        <template #append>
          <el-button icon="Search" @click="loadKnowledgeList" />
        </template>
      </el-input>
    </div>

    <!-- 知识库列表 -->
    <div class="kb-grid" v-loading="loading">
      <el-empty v-if="!knowledgeList.length && !loading" description="暂无知识库" />

      <el-card
        v-for="item in knowledgeList"
        :key="item.id"
        class="kb-card"
        shadow="hover"
      >
        <div class="kb-icon" :style="{ backgroundColor: item.color || '#409EFF' }">
          <el-icon :size="32" color="#fff">
            <Collection v-if="item.itemType === 1" />
            <Document v-else-if="item.itemType === 2" />
            <Folder v-else />
          </el-icon>
        </div>
        <div class="kb-info">
          <h4>{{ item.name }}</h4>
          <p class="description">{{ item.description || '暂无描述' }}</p>
          <div class="meta">
            <span>{{ item.itemCount || 0 }} 条目</span>
            <span>{{ item.createTime }}</span>
          </div>
        </div>
        <div class="kb-actions">
          <el-button type="primary" link @click.stop="viewDetail(item)">查看</el-button>
          <el-button type="danger" link @click.stop="handleDelete(item.id)">删除</el-button>
        </div>
      </el-card>
    </div>

    <!-- 创建知识库对话框 -->
    <el-dialog v-model="showCreateDialog" title="创建知识库" width="500px">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="createForm.name" placeholder="请输入知识库名称" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="createForm.color" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getKnowledgeList, createKnowledge, deleteKnowledge } from '@/api/knowledge'

const loading = ref(false)
const showCreateDialog = ref(false)
const keyword = ref('')
const knowledgeList = ref<any[]>([])

const createForm = reactive({
  name: '',
  description: '',
  color: '#409EFF'
})

onMounted(() => {
  loadKnowledgeList()
})

const loadKnowledgeList = async () => {
  loading.value = true
  try {
    const res: any = await getKnowledgeList()
    knowledgeList.value = res.data || []
  } catch (error) {
    // 已在拦截器处理
  } finally {
    loading.value = false
  }
}

const handleCreate = async () => {
  if (!createForm.name) {
    ElMessage.warning('请输入知识库名称')
    return
  }
  try {
    await createKnowledge(createForm)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    loadKnowledgeList()
  } catch (error) {
    // 已在拦截器处理
  }
}

const viewDetail = (item: any) => {
  // TODO: 跳转到知识库详情
  ElMessage.info('查看详情功能待实现')
}

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该知识库吗？', '提示', { type: 'warning' })
    await deleteKnowledge(id)
    ElMessage.success('删除成功')
    loadKnowledgeList()
  } catch (error) {
    if (error !== 'cancel') {
      // 已在拦截器处理
    }
  }
}
</script>

<style scoped>
.knowledge-container {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.kb-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.kb-card {
  display: flex;
  flex-direction: column;
}

.kb-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
}

.kb-info {
  flex: 1;
}

.kb-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
}

.description {
  color: #666;
  font-size: 13px;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
}

.kb-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #eee;
}
</style>
