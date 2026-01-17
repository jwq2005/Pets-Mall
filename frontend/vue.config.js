const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    proxy: {
      '/api': {
        target: 'http://localhost:8081',  // 你的后端地址和端口
        changeOrigin: true,
        pathRewrite: {
          '^/api': '/api' 
        }
      }
    }
  }
})
