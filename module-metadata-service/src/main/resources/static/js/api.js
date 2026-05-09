/**
 * api.js - API 请求封装和通用工具函数
 */

const API_BASE = '/api';

/**
 * API请求封装 - 自动处理ApiResponse包装
 */
async function api(url, options = {}) {
    try {
        const res = await fetch(url, {
            headers: { 'Content-Type': 'application/json', ...options.headers },
            ...options
        });
        const json = await res.json();
        // 自动提取ApiResponse中的data
        return json.data !== undefined ? json.data : json;
    } catch (e) {
        console.error('API请求失败:', e);
        return null;
    }
}

/**
 * Toast提示
 */
function showToast(message, type = 'success') {
    const toast = document.getElementById('toast');
    const icon = document.getElementById('toastIcon');
    const msg = document.getElementById('toastMessage');

    icon.textContent = type === 'success' ? '✅' : type === 'error' ? '❌' : type === 'loading' ? '⏳' : 'ℹ️';
    msg.textContent = message;
    toast.classList.remove('hidden');

    setTimeout(() => toast.classList.add('hidden'), 2500);
}

/**
 * 关闭模态框
 */
function closeModal() {
    document.getElementById('modal').classList.add('hidden');
    document.getElementById('modal').classList.remove('flex');
}
