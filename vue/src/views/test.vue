<template>
  <div>
    <span>姓：</span><input type="text" v-model="X" />
    <span>名：</span><input type="text" v-model="M" :disabled="!X"/>
        
    <div style="margin-top: 20px">
        <p>您的全名是：{{ fullName }}</p>
        <div v-if="fullName">
          <template v-if="foundPerson">
            <p>您的信息如下：</p>
            <span>年龄：{{ foundPerson.age }}</span>
            <span style="margin-left: 10px">性别：{{ foundPerson.sex }}</span>
          </template>
          <template v-else>
            <p>没有查到信息</p>
          </template>
        </div>
        
    </div>
  </div>
</template>
<script>
    export default {
      name: "Test",
      data() {
        return {
          X: '',
          M: '',
          person:[
            { name:'布青',age:"20",sex:"男"},
            { name:'张三丰',age:"120",sex:"男"},
            { name:'墨月',age:"30",sex:"女"},
            { name:'穆卓尔',age:"20",sex:"女"},
          ],

        }
      },
      computed: {
        fullName() {
          return (this.X || '') + (this.M || '')
        },
        foundPerson() {
          const n = this.fullName.trim()
          if (!n) return null
          return this.person.find(p => p.name === n) || null
        },
       
      },
      methods: {
        getX() {},
        onInput() {}
      }
    }
  </script>
