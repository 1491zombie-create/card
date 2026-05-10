import { defineStore } from 'pinia'
import * as cardApi from '../api/card'

export const useCardStore = defineStore('card', {
  state: () => ({
    cards: [],
    card: null,
    total: 0,
    loading: false,
    error: ''
  }),
  getters: {
    cardList: (state) => state.cards,
    currentCard: (state) => state.card,
    totalCards: (state) => state.total
  },
  actions: {
    // 获取卡牌列表
    async getCards(page = 1, size = 10) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.getCards(page, size)
        if (res.success) {
          this.cards = res.data.records
          this.total = res.data.total
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 根据分类获取卡牌
    async getCardsByCategory(category, page = 1, size = 10) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.getCardsByCategory(category, page, size)
        if (res.success) {
          this.cards = res.data.records
          this.total = res.data.total
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 搜索卡牌
    async searchCards(keyword, page = 1, size = 10) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.searchCards(keyword, page, size)
        if (res.success) {
          this.cards = res.data.records
          this.total = res.data.total
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 获取卡牌详情
    async getCardById(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.getCardById(id)
        this.card = res
        return res
      } catch (error) {
        this.error = error.message
        return null
      } finally {
        this.loading = false
      }
    },
    // 发布卡牌
    async publishCard(cardData) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.publishCard(cardData)
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 更新卡牌
    async updateCard(id, cardData) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.updateCard(id, cardData)
        if (res.success && this.card && this.card.id === id) {
          this.card = { ...this.card, ...cardData }
        }
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 下架卡牌
    async offShelf(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.offShelf(id)
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    },
    // 上架卡牌
    async onShelf(id) {
      this.loading = true
      this.error = ''
      try {
        const res = await cardApi.onShelf(id)
        return res
      } catch (error) {
        this.error = error.message
        return { success: false, message: error.message }
      } finally {
        this.loading = false
      }
    }
  }
})
