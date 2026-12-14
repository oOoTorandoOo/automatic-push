import { getUserCenter, bindPushCid } from '@/api/user'
import { TOKEN_KEY, USER_ID_KEY } from '@/enums/cacheEnums'
import cache from '@/utils/cache'
import { defineStore } from 'pinia'

interface UserSate {
    userInfo: Record<string, any>
    token: string | null
    temToken: string | null
}
export const useUserStore = defineStore({
    id: 'userStore',
    state: (): UserSate => ({
        userInfo: {},
        token: cache.get(TOKEN_KEY) || null,
        temToken: null
    }),
    getters: {
        isLogin: (state) => !!state.token
    },
    actions: {
        async getUser() {
            const { data } = await getUserCenter()
            this.userInfo = data
            // console.log('userInfo', JSON.stringify(this.userInfo))
            cache.set(USER_ID_KEY, data.appUser.id)
        },
        login(token: string) {
            this.token = token
            cache.set(TOKEN_KEY, token)

            // 登录成功后上报缓存的 CID
            // #ifdef APP-PLUS || APP-HARMONY
            const cid = uni.getStorageSync('PUSH_CID')
            if (cid) {
                bindPushCid({ cid }).catch(console.error)
            }
            // #endif
        },
        logout() {
            this.token = ''
            this.userInfo = {}
            cache.remove(TOKEN_KEY)
            cache.remove(USER_ID_KEY)
        }
    }
})
