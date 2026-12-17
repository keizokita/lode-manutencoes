/** "2024-03-15" → "15/03/2024". Sem usar Date, que deslocaria o dia conforme o fuso. */
export function formatarData(iso: string): string {
  return iso.split('-').reverse().join('/')
}
