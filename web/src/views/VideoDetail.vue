<template>
  <div class="video-detail" v-loading="loading">
    <el-page-header @back="goBack" :title="'返回'" :content="videoInfo.title || '视频详情'" />

    <div class="content" v-if="videoInfo.id">
      <!-- 视频播放区 -->
      <div class="player-section">
        <div class="player">
          <video v-if="videoInfo.videoUrl" controls :src="videoInfo.videoUrl" />
          <div v-else class="no-video">
            <el-icon :size="60"><VideoPlay /></el-icon>
            <p>暂无视频</p>
          </div>
        </div>
        <div class="video-info">
          <h2>{{ videoInfo.title }}</h2>
          <p class="description">{{ videoInfo.description || '暂无描述' }}</p>
          <div class="meta">
            <span>时长：{{ formatDuration(videoInfo.duration) }}</span>
            <span>上传时间：{{ videoInfo.createTime }}</span>
          </div>
        </div>
      </div>

      <!-- AI 分析结果 -->
      <div class="analysis-section">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="AI 摘要" name="summary">
            <div class="summary-content">
              <p v-if="analysisResult?.summary">{{ analysisResult.summary }}</p>
              <p v-else class="empty">暂无摘要，请等待 AI 分析完成</p>
            </div>
          </el-tab-pane>

          <el-tab-pane label="智能标签" name="tags">
            <div class="tags-content">
              <el-tag v-for="tag in analysisResult?.tags" :key="tag" type="info" style="margin-right: 8px">
                {{ tag }}
              </el-tag>
              <span v-if="!analysisResult?.tags?.length" class="empty">暂无标签</span>
            </div>
          </el-tab-pane>

          <el-tab-pane label="关键词" name="keywords">
            <div class="keywords-content">
              <el-tag v-for="kw in analysisResult?.keywords" :key="kw" type="warning" style="margin-right: 8px">
                {{ kw }}
              </el-tag>
              <span v-if="!analysisResult?.keywords?.length" class="empty">暂无关键词</span>
            </div>
          </el-tab-pane>

          <el-tab-pane label="思维导图" name="mindmap">
            <div class="mindmap-content">
              <div v-if="analysisResult?.mindmap" id="mindmap-chart" style="width: 100%; height: 400px"></div>
              <p v-else class="empty">暂无思维导图</p>
            </div>
          </el-tab-pane>
        </el-tabs>

        <!-- 操作按钮 -->
        <div class="actions">
          <el-button v-if="videoInfo.status === 1" type="primary" @click="handleAnalyze">
            触发 AI 分析
          </el-button>
          <el-button type="success" @click="addToKnowledge">
            存入知识库
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getVideoDetail, getAnalysisResult, triggerAnalysis } from '@/api/video'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const videoInfo = ref<any>({})
const analysisResult = ref<any>({})
const activeTab = ref('summary')

const videoId = Number(route.params.id)

onMounted(() => {
  loadVideoDetail()
})

watch(activeTab, (tab) => {
  if (tab === 'mindmap' && analysisResult.value?.mindmap) {
    // 延迟渲染思维导图
    setTimeout(renderMindmap, 100)
  }
})

const loadVideoDetail = async () => {
  loading.value = true
  try {
    const res: any = await getVideoDetail(videoId)
    videoInfo.value = res.data

    // 加载分析结果
    if (videoInfo.value.status === 3) {
      const analysisRes: any = await getAnalysisResult(videoId)
      analysisResult.value = analysisRes.data || {}
    }
  } catch (error) {
    // 已在拦截器处理
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const handleAnalyze = async () => {
  try {
    await triggerAnalysis(videoId, videoInfo.value.videoUrl)
    ElMessage.success('已触发 AI 分析，请稍后刷新查看结果')
    videoInfo.value.status = 2
  } catch (error) {
    // 已在拦截器处理
  }
}

const addToKnowledge = () => {
  // TODO: 弹出知识库选择框
  ElMessage.info('存入知识库功能待实现')
}

const formatDuration = (seconds: number) => {
  if (!seconds) return '0:00'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}

const renderMindmap = () => {
  // 使用 ECharts 渲染思维导图
  // 简化实现，实际项目中需要完整配置
  console.log('Render mindmap:', analysisResult.value?.mindmap)
}
</script>

<style scoped>
.video-detail {
  background-color: #fff;
  padding: 20px;
  border-radius: 4px;
}

.content {
  margin-top: 20px;
}

.player-section {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.player {
  width: 640px;
  aspect-ratio: 16/9;
  background-color: #000;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.player video {
  width: 100%;
  height: 100%;
}

.no-video {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #666;
}

.video-info {
  flex: 1;
}

.video-info h2 {
  margin: 0 0 16px 0;
}

.description {
  color: #666;
  margin-bottom: 16px;
  line-height: 1.6;
}

.meta {
  color: #999;
  font-size: 14px;
  display: flex;
  gap: 20px;
}

.analysis-section {
  margin-top: 20px;
}

.summary-content,
.tags-content,
.keywords-content {
  min-height: 100px;
  padding: 10px 0;
}

.empty {
  color: #999;
  font-style: italic;
}

.actions {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}
</style>
