import { createApp } from 'vue'
import { createPinia } from 'pinia'
import {
  NavBar,
  Tabbar,
  TabbarItem,
  Icon,
  Search,
  Tab,
  Tabs,
  Empty,
  Tag,
  Button,
  Popup,
  Form,
  Field,
  CellGroup,
  Picker,
  PullRefresh,
  Pagination,
  Dialog,
  Toast,
  Locale,
  Stepper,
} from 'vant'
import enUS from 'vant/es/locale/lang/en-US'
import 'vant/lib/index.css'
import './style.css'
import App from './App.vue'

Locale.use('en-US', enUS)

const app = createApp(App)

app.use(createPinia())

app.use(NavBar)
app.use(Tabbar)
app.use(TabbarItem)
app.use(Icon)
app.use(Search)
app.use(Tab)
app.use(Tabs)
app.use(Empty)
app.use(Tag)
app.use(Button)
app.use(Popup)
app.use(Form)
app.use(Field)
app.use(CellGroup)
app.use(Picker)
app.use(PullRefresh)
app.use(Pagination)
app.use(Dialog)
app.use(Toast)
app.use(Stepper)

app.mount('#app')