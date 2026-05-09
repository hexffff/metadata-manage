/**
 * app.js - 主应用逻辑：Tab 切换、统计刷新、通用下拉框加载
 */

let currentDatasourceId = null;

// 页面加载
document.addEventListener('DOMContentLoaded', () => {
    switchTab('datasource');
    refreshStats();
});

/**
 * Tab切换
 */
function switchTab(tab) {
    document.querySelectorAll('.tab-content').forEach(el => el.classList.add('hidden'));
    document.getElementById(`tab-${tab}`).classList.remove('hidden');
    document.querySelectorAll('.nav-btn').forEach(btn => {
        btn.classList.remove('bg-cyan-600/30', 'text-cyan-400');
        if (btn.id === `nav-${tab}`) btn.classList.add('bg-cyan-600/30', 'text-cyan-400');
    });
    const titles = { datasource: '数据源管理', metadata: '元数据', collection: '元数据采集', sql: 'SQL生成器', chat: 'AI对话', monitor: '系统监控' };
    document.getElementById('pageTitle').textContent = titles[tab] || tab;

    if (tab === 'datasource') loadDatasources();
    if (tab === 'metadata') { loadMetadataDatasources(); }
    if (tab === 'collection') loadCollectionDatasources();
    if (tab === 'sql') loadSqlDatasources();
    if (tab === 'chat') loadChatSessions();
    if (tab === 'monitor') loadMonitorData();
}

/**
 * 刷新统计
 */
async function refreshStats() {
    const datasources = await api(`${API_BASE}/datasources`);
    document.getElementById('stat-datasource').textContent = Array.isArray(datasources) ? datasources.length : '-';

    const tables = await api(`${API_BASE}/metadata/tables`);
    const count = Array.isArray(tables) ? tables.length : 0;
    document.getElementById('stat-table').textContent = count;
    document.getElementById('tableCount').textContent = count;

    const collections = await api(`${API_BASE}/metadata-collections`);
    document.getElementById('stat-collection').textContent = Array.isArray(collections) ? collections.length : '-';

    const sessions = await api(`${API_BASE}/chat/sessions?limit=100`);
    document.getElementById('stat-chat').textContent = Array.isArray(sessions) ? sessions.length : '-';
}

/**
 * 加载数据源下拉框（通用）
 * 用于：datasource tab 的 schema 选择、collection tab、sql tab
 */
async function loadDatasourceSelects() {
    const data = await api(`${API_BASE}/datasources`);
    if (!data) return;
    ['datasourceSelect', 'collectionDatasource', 'sqlDatasource'].forEach(id => {
        const sel = document.getElementById(id);
        if (sel) sel.innerHTML = '<option value="">选择数据源</option>' +
            (Array.isArray(data) ? data.map(ds => `<option value="${ds.id}">${ds.name}</option>`).join('') : '');
    });
}

function loadCollectionDatasources() { loadDatasourceSelects(); }
function loadSqlDatasources() { loadDatasourceSelects(); }

/**
 * 加载数据源 Schemas（用于 datasource tab 的 schema 下拉框）
 */
async function loadDatasourceSchemas() {
    const id = document.getElementById('datasourceSelect').value;
    if (!id) return;
    currentDatasourceId = id;
    const ds = await api(`${API_BASE}/datasources/${id}`);
    if (ds) document.getElementById('currentDatasource').textContent = ds.name;

    const schemas = await api(`${API_BASE}/metadata/schemas?datasourceId=${id}`);
    const sel = document.getElementById('schemaSelect');
    const schemaList = Array.isArray(schemas) ? schemas : [];
    sel.innerHTML = '<option value="">选择Schema</option>' + schemaList.map(s => `<option value="${s.name || s}">${s.name || s.fullName || s}</option>`).join('');
    if (schemaList.length > 0) {
        sel.value = schemaList[0].name || schemaList[0];
        loadTables();
    }
}
