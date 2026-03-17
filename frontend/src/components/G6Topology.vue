<template>
  <div ref="containerRef" class="graph-container"></div>
</template>

<script setup lang="ts">
import { Graph } from '@antv/g6';
import { onMounted, onUnmounted, ref, watch } from 'vue';

const props = defineProps<{
  nodes: Array<{ id: string; label: string; x: number; y: number }>;
  edges: Array<{ id: string; source: string; target: string }>;
}>();

const containerRef = ref<HTMLDivElement | null>(null);
let graph: Graph | null = null;

const renderGraph = () => {
  if (!containerRef.value) {
    return;
  }
  if (!graph) {
    graph = new Graph({
      container: containerRef.value,
      autoFit: 'view',
      data: {
        nodes: props.nodes.map((n) => ({ id: n.id, data: { label: n.label }, style: { x: n.x, y: n.y, size: 18 } })),
        edges: props.edges
      },
      node: {
        style: {
          fill: '#d6b88a',
          labelText: (d: { label?: string }) => d.label ?? ''
        }
      },
      edge: {
        style: {
          stroke: '#c9b9a3'
        }
      },
      behaviors: ['drag-canvas', 'zoom-canvas', 'drag-element'],
      layout: {
        type: 'grid'
      }
    });
    graph.render();
    return;
  }
  graph.setData({
    nodes: props.nodes.map((n) => ({ id: n.id, data: { label: n.label }, style: { x: n.x, y: n.y, size: 18 } })),
    edges: props.edges
  });
  graph.render();
};

onMounted(renderGraph);
watch(() => [props.nodes, props.edges], renderGraph, { deep: true });

onUnmounted(() => {
  graph?.destroy();
  graph = null;
});
</script>

<style scoped>
.graph-container {
  width: 100%;
  height: 420px;
  border: 1px solid #dfd8cf;
  border-radius: 14px;
  background: #fcfaf6;
}
</style>
