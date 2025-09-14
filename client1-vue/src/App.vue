<script setup>
import {useRoute} from "vue-router";
import {watch} from "vue";
import axios from "axios";
const route = useRoute()
const login = () => {
  window.location.href = 'http://localhost:5173?redirect=http://localhost:5174/'
}

watch(() => route.query.code, async (code) => {
  console.log("code:", code)

  if(code) {
    const res = await axios.get("http://localhost:8081/getInfo", {
      params: {
        code: code
      }
    })

    console.log(res.data);
  }
})
</script>

<template>
  <button @click="login">登录</button>
</template>

<style scoped>
header {
  line-height: 1.5;
  max-height: 100vh;
}

.logo {
  display: block;
  margin: 0 auto 2rem;
}

nav {
  width: 100%;
  font-size: 12px;
  text-align: center;
  margin-top: 2rem;
}

nav a.router-link-exact-active {
  color: var(--color-text);
}

nav a.router-link-exact-active:hover {
  background-color: transparent;
}

nav a {
  display: inline-block;
  padding: 0 1rem;
  border-left: 1px solid var(--color-border);
}

nav a:first-of-type {
  border: 0;
}

@media (min-width: 1024px) {
  header {
    display: flex;
    place-items: center;
    padding-right: calc(var(--section-gap) / 2);
  }

  .logo {
    margin: 0 2rem 0 0;
  }

  header .wrapper {
    display: flex;
    place-items: flex-start;
    flex-wrap: wrap;
  }

  nav {
    text-align: left;
    margin-left: -1rem;
    font-size: 1rem;

    padding: 1rem 0;
    margin-top: 1rem;
  }
}
</style>
