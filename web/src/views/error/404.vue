<template>
  <div class="page-container">
    <el-result icon="warning" title="404" sub-title="页面不存在或对应组件未实现">
      <template #extra>
        <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>
