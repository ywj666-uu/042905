<template>
  <el-card class="skeleton-card">
    <div class="skeleton-header">
      <el-skeleton-item variant="text" style="width: 120px; height: 20px" />
      <div class="header-right">
        <el-skeleton-item variant="text" style="width: 100px; height: 16px" />
        <el-skeleton-item variant="text" style="width: 60px; height: 24px; border-radius: 4px" />
      </div>
    </div>
    
    <div class="skeleton-content">
      <el-skeleton-item variant="text" style="width: 60%; height: 24px; margin-bottom: 16px" />
      
      <div class="skeleton-info">
        <el-skeleton-item variant="text" style="width: 180px; height: 18px; margin-bottom: 8px" />
        <el-skeleton-item variant="text" style="width: 220px; height: 18px; margin-bottom: 8px" />
        <el-skeleton-item variant="text" style="width: 150px; height: 18px" />
      </div>
      
      <div class="skeleton-amount">
        <el-skeleton-item variant="text" style="width: 60px; height: 16px; margin-bottom: 8px" />
        <el-skeleton-item variant="text" style="width: 100px; height: 28px" />
      </div>
    </div>
    
    <div class="skeleton-actions">
      <el-skeleton-item variant="text" style="width: 80px; height: 32px; border-radius: 4px" />
      <el-skeleton-item variant="text" style="width: 80px; height: 32px; border-radius: 4px" />
    </div>
  </el-card>
</template>

<script setup>
</script>

<style scoped>
.skeleton-card {
  border-radius: 12px;
}

.skeleton-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  margin-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.skeleton-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.skeleton-info {
  flex: 1;
}

.skeleton-amount {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  min-width: 120px;
}

.skeleton-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
</style>
