<template>
  <footer class="app-footer">
    <div class="footer-content">
      <div class="footer-section">
        <h4>🎮 GAMEMARKET</h4>
        <p>专业的游戏道具交易平台，安全、便捷、高效</p>
      </div>
      
      <div class="footer-section">
        <h4>快速链接</h4>
        <router-link to="/">首页</router-link>
        <router-link to="/items">道具商城</router-link>
        <router-link to="/orders">我的订单</router-link>
      </div>
      
      <div class="footer-section">
        <h4>帮助中心</h4>
        <a href="#">交易规则</a>
        <a href="#">安全保障</a>
        <a href="#">联系客服</a>
      </div>
      
      <div class="footer-section">
        <h4>关注我们</h4>
        <div class="social-links">
          <span>📱 微信</span>
          <span>📘 微博</span>
          <span>📺 B站</span>
        </div>
      </div>
    </div>
    
    <div class="footer-bottom">
      <p>© 2024 GameMarket. All rights reserved. | 仅供学习交流使用</p>
    </div>
  </footer>
</template>

<style lang="scss" scoped>
.app-footer {
  background: var(--bg-secondary);
  border-top: 1px solid var(--border-color);
  margin-top: 40px;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 40px 20px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
}

.footer-section {
  h4 {
    font-family: 'Orbitron', sans-serif;
    color: var(--primary-color);
    margin-bottom: 16px;
    font-size: 16px;
  }
  
  p {
    color: var(--text-muted);
    font-size: 14px;
    line-height: 1.8;
  }
  
  a {
    display: block;
    color: var(--text-secondary);
    margin-bottom: 10px;
    font-size: 14px;
    
    &:hover {
      color: var(--primary-color);
    }
  }
  
  .social-links {
    display: flex;
    flex-direction: column;
    gap: 10px;
    
    span {
      color: var(--text-secondary);
      font-size: 14px;
    }
  }
}

.footer-bottom {
  border-top: 1px solid var(--border-color);
  padding: 20px;
  text-align: center;
  
  p {
    color: var(--text-muted);
    font-size: 13px;
  }
}

@media (max-width: 768px) {
  .footer-content {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>

