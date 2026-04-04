declare module 'vanta/src/vanta.birds.js' {
  import type * as THREE_NS from 'three'

  export interface VantaBirdsOptions {
    el: HTMLElement
    THREE: typeof THREE_NS
    mouseControls?: boolean
    touchControls?: boolean
    gyroControls?: boolean
    minHeight?: number
    minWidth?: number
    scale?: number
    scaleMobile?: number
    color1?: number
    color2?: number
    backgroundColor?: number
    birdSize?: number
    wingSpan?: number
    quantity?: number
    speedLimit?: number
    separation?: number
    alignment?: number
    cohesion?: number
  }

  export interface VantaEffect {
    destroy: () => void
  }

  const BIRDS: (options: VantaBirdsOptions) => VantaEffect
  export default BIRDS
}
