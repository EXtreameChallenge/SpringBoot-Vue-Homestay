import router from "@/router/index"
import store from "@/store"

/**路由守卫，每次请求都要先在这里进行判断 */
router.beforeEach((to,from,next)=>{
    const whiteList=['/','/login','/register']
    const token=store.getters.GET_TOKEN;
    if(token){
        next();
    }else{
        if(whiteList.includes(to.path) || /^\/detail/.test(to.path)){
            next();
        }else{
            next("/login")
        }
    }
})
