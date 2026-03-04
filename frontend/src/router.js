import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from './layout/MainLayout.vue'
import Dashboard from './views/Dashboard.vue'
import EquipmentList from './views/EquipmentList.vue'
import BorrowReturn from './views/BorrowReturn.vue'
import RepairScrap from './views/RepairScrap.vue'
import Consumables from './views/Consumables.vue'
import Statistics from './views/EquipmentStatistics.vue'
import Login from './views/Login.vue'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: Login,
        meta: { public: true }
    },
    {
        path: '/',
        component: MainLayout,
        children: [
            { path: '', name: 'Dashboard', component: Dashboard },
            { path: 'equipment', name: 'Equipment', component: EquipmentList },
            { path: 'borrow', name: 'Borrow', component: BorrowReturn },
            { path: 'repair', name: 'Repair', component: RepairScrap },
            { path: 'governance', name: 'Governance', component: () => import('./views/LabGovernance.vue') },
            { path: 'consumables', name: 'Consumables', component: Consumables },
            { path: 'consumables/stats', name: 'ConsumableStats', component: () => import('./views/ConsumableStatistics.vue') },
            { path: 'statistics', name: 'Statistics', component: Statistics }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const user = localStorage.getItem('user')
    if (!to.meta.public && !user) {
        next({ name: 'Login', query: { redirect: to.fullPath } })
    } else if (to.name === 'Login' && user) {
        next({ name: 'Dashboard' })
    } else {
        next()
    }
})

export default router
