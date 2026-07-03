import axios from 'axios'
import router from "@/router";
import { ElMessage } from 'element-plus';

// 防止多个401响应同时弹出重复提示
let isRedirectingToLogin = false;

const request = axios.create({
    baseURL: '/api',  // 注意！！ 这里是全局统一加上了 '/api' 前缀，也就是说所有接口都会加上'/api'前缀在，页面里面写接口的时候就不要加 '/api'了，否则会出现2个'/api'，类似 '/api/api/user'这样的报错，切记！！！
    timeout: 5000,

})

// request 拦截器
// 可以自请求发送前对请求做一些处理
// 比如统一加token，对请求参数统一加密
request.interceptors.request.use(config => {
    if(config && config?.headers){
        config.headers['Content-Type'] = 'application/json;charset=utf-8';
        config.headers['X-Real-IP'] = sessionStorage.getItem('ip');
        // token存储时经过JSON.stringify，读取时需要JSON.parse去除多余引号
        const raw = sessionStorage.getItem("token");
        if (raw) {
            try {
                const token = JSON.parse(raw);
                if (token) {
                    config.headers['satoken'] = token;
                }
            } catch (e) {
                // 兼容未序列化的旧token
                config.headers['satoken'] = raw;
            }
        }
    }
    return config
}, error => {
    return Promise.reject(error)
});

// response 拦截器
// 可以在接口响应后统一处理结果
request.interceptors.response.use(
    response => {
        let res = response.data;
        // 如果是返回的文件
        if (response.config.responseType === 'blob') {
            return res
        }
        // 兼容服务端返回的字符串数据
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }
        // 统一校验返回码，非200/0视为业务错误
        if (res && res.code !== '200' && res.code !== 200 && res.code !== '0') {
            ElMessage.error(res.msg || '请求失败')
            return Promise.reject(new Error(res.msg || '请求失败'))
        }
        return res;
    },
    error => {
        if (error.response) {
            const status = error.response.status
            if ((status === 401 || status === 403) && !isRedirectingToLogin) {
                isRedirectingToLogin = true;
                ElMessage.error('登录已过期，请重新登录')
                sessionStorage.clear()
                router.push('/login')
                // 2秒后重置标志，允许下次重新触发
                setTimeout(() => { isRedirectingToLogin = false; }, 2000);
            } else if ((status === 401 || status === 403) && isRedirectingToLogin) {
                // 已经在跳转中，静默忽略后续401
            } else if (error.response.data && error.response.data.msg) {
                ElMessage.error(error.response.data.msg)
            } else {
                ElMessage.error('请求失败，请检查网络或联系管理员')
            }
        } else {
            ElMessage.error('网络异常，请稍后重试')
        }
        return Promise.reject(error)
    }
)


export default request
