<template>
  <div class="login-page">
    <el-dialog v-model="showDialog" title="登录成功" width="500px" >
      <p>
        登录成功！{{ time }} 秒后将跳转到
        <a target="_blank">{{ targetUrl }}</a>
        <br/>
        如果未自动跳转，请点击链接。
      </p>
    </el-dialog>
    <el-card class="login-card" shadow="hover">
      <div class="logo">IdP - 登录</div>

      <el-form :model="form" :rules="rules" ref="loginForm" size="medium" label-width="0">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="账 号" prefix-icon="el-icon-user"></el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="密码"
              prefix-icon="el-icon-lock"
          >
            <template #suffix>
              <el-button type="text" @click="toggleShowPassword" class="toggle-btn">
                <i :class="showPassword ? 'el-icon-view' : 'el-icon-view-off'"></i>
              </el-button>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item>
          <div class="row between">
            <el-checkbox v-model="form.remember">记住我</el-checkbox>
            <a class="forgot" @click.prevent="onForgot">忘记密码？</a>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="full" :loading="loading" @click="onSubmit">登录</el-button>
        </el-form-item>

        <el-form-item>
          <div class="row center muted">
            还没有账号？ <a @click.prevent="onRegister">立即注册</a>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch , computed } from 'vue'
import axios from 'axios'
import {useRoute} from "vue-router";

const route = useRoute()
const loginForm = ref(null)
const loading = ref(false)
const showPassword = ref(false)

const redirect = ref('')
// 监听是否有路由参数
watch(()=> route.query.redirect, (url) => {
  if (url) {
    redirect.value = url
    console.log("redirect:", redirect.value)
  }
})
const showDialog = ref(false)
const time = ref(3)
const code = ref()

const targetUrl = computed(() => {
  return redirect.value + (code.value ? "?code=" + code.value : "")
})

function startLoginCountdown() {
  time.value = 3
  showDialog.value = true

  const timer = setInterval(() => {
    time.value--
    if (time.value <= 0) {
      clearInterval(timer)
      showDialog.value = false
      // 跳转逻辑，可使用 router.push 或 window.location.href
      // router.push(targetUrl.value)
      window.location.href = targetUrl.value
    }
  }, 1000)
}


const form = reactive({
  username: '',
  password: '',
  remember: true,
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

onMounted(async () => {
  // 如果之前记住用户名，自动填充
  try {
    const saved = localStorage.getItem('login_remember_username')
    if (saved) form.username = saved
  } catch (e) {
    // ignore
  }

  let token = sessionStorage.getItem('login_remember_username');
  if (token) {
    showDialog.value = true
    const res = await axios.get('/api/code', {
      params: {
        token: token
      }
    })

    code.value = res.data
    startLoginCountdown()
  }

  // console.log("mounted redirect:", route.query.redirect)
})

function toggleShowPassword() {
  showPassword.value = !showPassword.value
}

async function onSubmit() {
  if (!loginForm.value) return
  loginForm.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true

      // 示例登录请求，请替换为你的后端接口
      const resp = await axios.post('/api/login', {
        username: form.username,
        password: form.password,
      }, {withCredentials: true})

    sessionStorage.setItem('login_remember_username', 'cs')
    if (redirect.value) {
      code.value = resp.data
      startLoginCountdown()
    }

    loading.value = false
  })
}

function onForgot() {
  // 跳转到忘记密码页
  window.location.href = '/forgot-password'
}

function onRegister() {
  // 跳转到注册页
  window.location.href = '/register'
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(180deg, #f3f7fb 0%, #ffffff 100%);
  padding: 24px;
}
.login-card {
  width: 420px;
  padding: 28px;
}
.logo {
  font-size: 20px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 18px;
}
.row {
  display: flex;
  align-items: center;
}
.between { justify-content: space-between; }
.center { justify-content: center; }
.full { width: 100%; }
.muted { color: #909399; font-size: 13px }
.forgot { color: #409eff; cursor: pointer; }
.toggle-btn { padding: 0 6px; }
</style>
