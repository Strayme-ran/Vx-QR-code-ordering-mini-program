import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    shopId: 1
  },
  mutations: {
    setShopId(state, shopId) {
      state.shopId = shopId
    }
  },
  actions: {
  },
  modules: {
  }
})