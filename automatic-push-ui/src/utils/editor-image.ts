import cache from '@/utils/cache'
import { uploadImage } from '@/api/app'
import { getToken } from '@/utils/auth'

async function normalizeUploadFile(fileOrPath: any, fileName = 'image.png') {
  if (!fileOrPath) return null
  if (typeof File !== 'undefined' && fileOrPath instanceof File) return fileOrPath
  if (typeof Blob !== 'undefined' && fileOrPath instanceof Blob) {
    return new File([fileOrPath], fileName, { type: fileOrPath.type || 'image/png' })
  }
  if (typeof fileOrPath === 'string') {
    if (fileOrPath.startsWith('blob:') || fileOrPath.startsWith('http') || fileOrPath.startsWith('data:')) {
      const resp = await fetch(fileOrPath)
      const blob = await resp.blob()
      const ext = (blob.type && blob.type.split('/')[1]) || 'png'
      return new File([blob], fileName.includes('.') ? fileName : `image.${ext}`, { type: blob.type || 'image/png' })
    }
  }
  return fileOrPath
}

/** 与选品页编辑器相同的图片上传，返回可插入的 fileUrl。 */
export async function uploadEditorImage(fileOrPath: any) {
  const file = await normalizeUploadFile(fileOrPath)
  if (!file) throw new Error('无效的图片文件')
  if (typeof file === 'string') {
    const res: any = await uploadImage(file, getToken())
    if (res && res.code === 0 && res.data && res.data.fileUrl) return res.data.fileUrl as string
    throw new Error((res && res.msg) || '上传失败')
  }
  return new Promise<string>((resolve, reject) => {
    const token = getToken()
    const tenantId = cache.getTenant()
    const isH5Env = import.meta.env.VITE_IS_H5 === 'true'
    const baseUrl = isH5Env ? '/api' : import.meta.env.VITE_APP_BASE_URL || ''
    const xhr = new XMLHttpRequest()
    xhr.open('POST', baseUrl + '/push/file/upload')
    xhr.setRequestHeader('Authorization', `Bearer ${token}`)
    xhr.setRequestHeader('TENANT-ID', String(tenantId ?? ''))
    xhr.setRequestHeader('CLIENT-TOC', 'Y')
    xhr.onload = () => {
      if (xhr.status !== 200) {
        uni.showToast({ title: '图片上传失败', icon: 'none' })
        reject(new Error('上传失败'))
        return
      }
      try {
        const res = JSON.parse(xhr.responseText)
        if (res.code === 0 && res.data && res.data.fileUrl) resolve(res.data.fileUrl)
        else {
          uni.showToast({ title: '图片上传失败', icon: 'none' })
          reject(new Error(res.msg || '上传失败'))
        }
      } catch (e) {
        reject(e)
      }
    }
    xhr.onerror = () => {
      uni.showToast({ title: '图片上传失败', icon: 'none' })
      reject(new Error('网络错误'))
    }
    const formData = new FormData()
    formData.append('file', file)
    xhr.send(formData)
  })
}
