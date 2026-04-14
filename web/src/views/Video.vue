<template>
  <div class="video-container">
    <!-- 工具栏 -->
    <div class="toolbar">
      <el-button type="primary" @click="showUploadDialog = true">
        <el-icon><Upload /></el-icon>
        上传视频
      </el-button>
      <el-input
        v-model="keyword"
        placeholder="搜索视频"
        style="width: 200px"
        clearable
        @clear="loadVideos"
        @keyup.enter="loadVideos"
      >
        <template #append>
          <el-button icon="Search" @click="loadVideos" />
        </template>
      </el-input>
    </div>

    <!-- 视频列表 -->
    <div class="video-grid" v-loading="loading">
      <el-empty v-if="!videoList.length && !loading" description="暂无视频" />

      <div v-else class="grid">
        <el-card
          v-for="item in videoList"
          :key="item.id"
          class="video-card"
          shadow="hover"
          @click="goDetail(item.id)"
        >
          <div class="cover">
            <img v-if="item.coverUrl" :src="item.coverUrl" />
            <div v-else class="cover-placeholder">
              <el-icon :size="40"><VideoPlay /></el-icon>
            </div>
            <span class="duration" v-if="item.duration">
              {{ formatDuration(item.duration) }}
            </span>
          </div>
          <div class="info">
            <h4 class="title">{{ item.title }}</h4>
            <div class="meta">
              <span class="status" :class="'status-' + item.status">
                {{ getStatusText(item.status) }}
              </span>
              <span class="date">{{ item.createTime }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadVideos"
      />
    </div>

    <!-- 上传对话框 -->
    <el-dialog v-model="showUploadDialog" title="上传视频" width="500px">
      <el-form :model="uploadForm" label-width="80px">
        <el-form-item label="视频标题">
          <el-input v-model="uploadForm.title" placeholder="请输入视频标题" />
        </el-form-item>
        <el-form-item label="视频描述">
          <el-input
            v-model="uploadForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入视频描述"
          />
        </el-form-item>
        <el-form-item label="选择文件">
          <el-upload
            drag
            :auto-upload="false"
            :limit="1"
            accept="video/*"
            v-model:file-list="fileList"
          >
            <el-icon><Upload /></el-icon>
            <span>将视频文件拖到此处，或<em>点击上传</em></span>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showUploadDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpload" :loading="uploading">
          开始上传
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getVideoList } from '@/api/video'

const router = useRouter()

const loading = ref(false)
const videoList = ref<any[]>([])
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const keyword = ref('')
const showUploadDialog = ref(false)
const uploading = ref(false)
const fileList = ref<any[]>([])

const uploadForm = reactive({
  title: '',
  description: ''
})

onMounted(() => {
  loadVideos()
})

const loadVideos = async () => {
  loading.value = true
  try {
    const res: any = await getVideoList(page.value, pageSize.value)
    videoList.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    // 已在拦截器处理
  } finally {
    loading.value = false
  }
}

const goDetail = (id: number) => {
  router.push(`/video/${id}`)
}

const handleUpload = () => {
  if (!uploadForm.title) {
    ElMessage.warning('请输入视频标题')
    return
  }
  if (!fileList.value.length) {
    ElMessage.warning('请选择视频文件')
    return
  }
  // TODO: 实现实际上传逻辑
  ElMessage.info('上传功能待实现')
}

const formatDuration = (seconds: number) => {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  if (h > 0) {
    return `${h}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`
  }
  return `${m}:${s.toString().padStart(2, '0')}`
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待处理',
    1: '已上传',
    2: '分析中',
    3: '已完成',
    4: '失败'
  }
  return map[status] || '未知'
}
</script>

<style scoped>
.video-container {
  padding: 0;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.video-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.video-card:hover {
  transform: translateY(-4px);
}

.cover {
  position: relative;
  aspect-ratio: 16/9;
  background-color: #000;
  border-radius: 4px;
  overflow: hidden;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #1a1a1a;
  color: #666;
}

.duration {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background-color: rgba(0, 0, 0, 0.7);
  color: #fff;
  padding: 2px 6px;
  border-radius: 2px;
  font-size: 12px;
}

.info {
  padding: 12px 4px;
}

.title {
  font-size: 14px;
  font-weight: 500;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.status {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
}

.status-0 {
  background-color: #e6e6e6;
  color: #666;
}

.status-1 {
  background-color: #409eff;
  color: #fff;
}

.status-2 {
  background-color: #e6a23c;
  color: #fff;
}

.status-3 {
  background-color: #67c23a;
  color: #fff;
}

.status-4 {
  background-color: #f56c6c;
  color: #fff;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
