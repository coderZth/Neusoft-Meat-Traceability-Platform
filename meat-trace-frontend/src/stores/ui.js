import { defineStore } from 'pinia'

export const useUiStore = defineStore('ui', {
  state: () => ({
    darkMode: localStorage.getItem('nfts_dark_mode') !== 'false',
    operationTips: localStorage.getItem('nfts_operation_tips') !== 'false',
    importValidate: localStorage.getItem('nfts_import_validate') !== 'false',
  }),
  actions: {
    toggleDarkMode() {
      this.setDarkMode(!this.darkMode)
    },
    setDarkMode(value) {
      this.darkMode = value
      localStorage.setItem('nfts_dark_mode', String(value))
      document.documentElement.classList.toggle('theme-dark', this.darkMode)
    },
    setOperationTips(value) {
      this.operationTips = value
      localStorage.setItem('nfts_operation_tips', String(value))
    },
    setImportValidate(value) {
      this.importValidate = value
      localStorage.setItem('nfts_import_validate', String(value))
    },
  },
})
