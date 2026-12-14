import { TOKEN_KEY, USER_ID_KEY } from '@/enums/cacheEnums'
import cache from './cache'

export function getToken() {
    return cache.get(TOKEN_KEY) || ''
}

export function getUserId() {
    return cache.get(USER_ID_KEY) || ''
}
