<template>
  <div class="vanta-root">
    <div ref="vantaRef" class="vanta-bg" aria-hidden="true" />
    <div class="vanta-overlay" aria-hidden="true" />
  </div>
</template>

<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'

const vantaRef = ref<HTMLElement | null>(null)
let vantaEffect: { destroy: () => void } | null = null
let cancelled = false

onMounted(() => {
  nextTick(() => {
    if (!vantaRef.value) return
    void (async () => {
      try {
        // three@0.134.x 与 vanta@0.5 兼容（新版 three 已移除 PlaneBufferGeometry 等别名）
        const [THREE, { default: BIRDS }] = await Promise.all([
          import('three'),
          import('vanta/src/vanta.birds.js')
        ])
        if (cancelled || !vantaRef.value) return
        vantaEffect = BIRDS({
          el: vantaRef.value,
          THREE,
          mouseControls: true,
          touchControls: true,
          gyroControls: false,
          minHeight: 200,
          minWidth: 200,
          scale: 1,
          scaleMobile: 1,
          color1: 14381274,
          color2: 16443110,
          backgroundColor: 0x0b1220,
          birdSize: 1.15,
          wingSpan: 22,
          quantity: 3,
          speedLimit: 4.5,
          separation: 25,
          alignment: 22,
          cohesion: 22
        })
      } catch (e) {
        console.warn('Vanta BIRDS 初始化失败，使用纯色背景', e)
      }
    })()
  })
})

onBeforeUnmount(() => {
  cancelled = true
  vantaEffect?.destroy()
  vantaEffect = null
})
</script>

<style scoped>
.vanta-root {
  position: absolute;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}

.vanta-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  pointer-events: auto;
}

.vanta-bg :deep(canvas) {
  display: block;
}

.vanta-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
  background: radial-gradient(ellipse 80% 70% at 70% 40%, transparent 0%, rgba(11, 18, 32, 0.55) 70%),
    linear-gradient(105deg, rgba(11, 18, 32, 0.75) 0%, transparent 45%);
}
</style>
