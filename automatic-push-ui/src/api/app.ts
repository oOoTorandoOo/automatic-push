import cache from "@/utils/cache";
import request from "@/utils/request";

interface SmsCaptchaPayload {
    code: string;
    randomStr: string;
}

//发送短信
export function smsSend(data: object) {
    return request.post({ url: "/push/appmobile/sendSms", data });
}

export function queryTenantList() {
    return request.get({ url: "/push/admin/tenant/list" });
}

/**
 * 企业微信登陆，调用code2Session接口 获取员工id，
 * @param code 
 * @returns 
 */
export function getCpUserId(code: string) {
    return request.get({ url: "/push/cp/getUserId/" + code });
}

/**
 * 企业微信处理逻辑，
 * 根据员工号获取企业微信用户信息
 * @param code 
 * @returns 
 */
export function getCpUserByEmployeeNo(employeeNo: string) {
    return request.post({ url: "/push/appuser/cp/getEmployee/" + employeeNo });
}


/**
 * 小程序绑定企业员工
 * @param data 
 * @returns 
 */
export function bindCpUser(data: any) {
    return request.post({ url: "/push/appuser/cp/bind", data });
}

export function getConfig() {
    return request.get({ url: "/push/index/config" });
}

export function getVariableConfig(code: string) {
    return request.get({ url: "/push/config/variable/" + code });
}
export function getAppModeConfig() {
    return request.get({ url: "/push/config/getAppModeConfig" });
}

export function getPolicy(data: any) {
    return request.get({ url: "/push/index/policy", data: data });
}

export function uploadImage(file: any, token?: string) {
    return request.uploadFile({
        url: "/push/file/upload",
        filePath: file,
        name: "file",
        header: {
            Authorization: `Bearer ${token}`,
            "TENANT-ID": cache.getTenant(),
        },
        fileType: "image",
    });
}

export function wxJsConfig(data: any) {
    return request.get({ url: "/push/wechat/jsConfig", data });
}

/**
 * @description 获取系统数据字典通过组名
 * @return { Promise }
 */
export function getDataByGroupName(groupName: string) {
    return request.get({ url: `/push/system/data/${groupName}` })
}

/**
 * 获取app版本信息
 * @returns 
 */
export function getAppVersion() {
    return request.get({ url: `/push/version/last` })
}
