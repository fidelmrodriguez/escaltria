import { computed, ref, type MaybeRefOrGetter, toValue } from 'vue'

function normalize(value: string) {
  return value
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .toLocaleLowerCase('pt-BR')
}

export function useSearch<T>(items: MaybeRefOrGetter<T[]>, searchable: (item: T) => string) {
  const query = ref('')
  const filtered = computed(() => {
    const term = normalize(query.value.trim())
    return toValue(items).filter((item) => normalize(searchable(item)).includes(term))
  })
  return { query, filtered }
}
