<template>
  <div class="item-card" @click="goToDetail">
    <div class="item-image">
      <img :src="item.image || defaultImage" :alt="item.name" />
      <span class="tag-rarity" :class="getRarityClass(item.rarity)">
        {{ item.rarity || '普通' }}
      </span>
      <span class="game-tag">{{ item.gameName }}</span>
    </div>
    
    <div class="item-info">
      <h3 class="item-name">{{ item.name }}</h3>
      <p class="item-desc">{{ item.description || '暂无描述' }}</p>
      
      <div class="item-meta">
        <span class="server">{{ item.serverName }}</span>
        <span class="stock" v-if="item.stock > 0">库存: {{ item.stock }}</span>
        <span class="stock sold-out" v-else>已售罄</span>
      </div>
      
      <div class="item-footer">
        <div class="price">
          <span class="currency">¥</span>{{ item.price?.toFixed(2) }}
          <span class="original" v-if="item.originalPrice > item.price">
            ¥{{ item.originalPrice?.toFixed(2) }}
          </span>
        </div>
        <span class="sales">已售 {{ item.sales || 0 }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const props = defineProps({
  item: {
    type: Object,
    required: true
  }
})

const router = useRouter()
const defaultImage = 'https://picsum.photos/400/300?random=' + Math.random()

const goToDetail = () => {
  router.push(`/item/${props.item.id}`)
}

const getRarityClass = (rarity) => {
  const rarityMap = {
    '传说': 'legendary',
    '典藏': 'legendary',
    '五星': 'epic',
    '史诗': 'epic',
    '至臻': 'epic',
    '稀有': 'rare',
    '限定': 'rare',
    '绝版': 'legendary'
  }
  return rarityMap[rarity] || 'common'
}
</script>

<style lang="scss" scoped>
.item-card {
  background: var(--gradient-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--primary-color);
    box-shadow: var(--glow-primary);
    transform: translateY(-8px);
    
    .item-image img {
      transform: scale(1.1);
    }
  }
}

.item-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s ease;
  }
  
  .tag-rarity {
    position: absolute;
    top: 12px;
    left: 12px;
  }
  
  .game-tag {
    position: absolute;
    bottom: 12px;
    right: 12px;
    background: rgba(0, 0, 0, 0.7);
    color: var(--text-primary);
    padding: 4px 12px;
    border-radius: 15px;
    font-size: 12px;
  }
}

.item-info {
  padding: 16px;
}

.item-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-desc {
  font-size: 13px;
  color: var(--text-muted);
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.5;
  height: 39px;
}

.item-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
  
  .server, .stock {
    font-size: 12px;
    color: var(--text-secondary);
    background: var(--bg-secondary);
    padding: 4px 10px;
    border-radius: 12px;
  }
  
  .sold-out {
    color: var(--danger-color);
  }
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .price {
    font-family: 'Orbitron', sans-serif;
    font-size: 20px;
    font-weight: 700;
    color: var(--accent-color);
    
    .currency {
      font-size: 14px;
    }
    
    .original {
      font-size: 12px;
      color: var(--text-muted);
      text-decoration: line-through;
      margin-left: 6px;
    }
  }
  
  .sales {
    font-size: 12px;
    color: var(--text-muted);
  }
}
</style>

