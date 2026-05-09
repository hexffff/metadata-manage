/**
 * monitor.js - 系统监控模块
 */

/**
 * 加载系统监控数据
 */
async function loadMonitorData() {
    const datasources = await api(`${API_BASE}/datasources`);
    const tables = await api(`${API_BASE}/metadata/tables`);
    const collections = await api(`${API_BASE}/metadata-collections`);
    const sessions = await api(`${API_BASE}/chat/sessions?limit=100`);

    document.getElementById('mon-datasource').textContent = Array.isArray(datasources) ? datasources.length : '-';
    document.getElementById('mon-table').textContent = Array.isArray(tables) ? tables.length : '-';
    document.getElementById('mon-collection').textContent = Array.isArray(collections) ? collections.length : '-';
    document.getElementById('mon-chat').textContent = Array.isArray(sessions) ? sessions.length : '-';
}
