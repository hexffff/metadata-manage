/**
 * collection.js - 元数据采集模块
 */

/**
 * 开始采集
 */
async function startCollection() {
    const dsId = document.getElementById('collectionDatasource').value;
    if (!dsId) { showToast('请选择数据源', 'error'); return; }

    const btn = document.getElementById('collectBtn');
    btn.textContent = '采集中...';
    btn.disabled = true;

    const options = {
        datasourceId: dsId,
        collectTables: document.getElementById('collectTables').checked,
        collectColumns: document.getElementById('collectColumns').checked,
        collectPrimaryKeys: document.getElementById('collectPrimaryKeys').checked,
        collectForeignKeys: document.getElementById('collectForeignKeys').checked,
        collectIndexes: document.getElementById('collectIndexes').checked
    };

    const result = await api(`${API_BASE}/metadata-collections/execute`, {
        method: 'POST',
        body: JSON.stringify(options)
    });

    btn.textContent = '🚀 开始采集';
    btn.disabled = false;

    if (result) {
        showToast('采集成功！', 'success');
        loadCollectionHistory();
        refreshStats();
    } else {
        showToast('采集失败，请检查数据源连接', 'error');
    }
}

/**
 * 加载采集历史
 */
async function loadCollectionHistory() {
    const data = await api(`${API_BASE}/metadata-collections`);
    const list = Array.isArray(data) ? data : [];

    if (list.length === 0) {
        document.getElementById('collectionHistory').innerHTML = '<div class="text-center text-slate-500 py-4">暂无采集记录</div>';
        return;
    }

    document.getElementById('collectionHistory').innerHTML = list.map(c => `
        <div class="p-3 bg-slate-700/30 rounded-lg">
            <div class="flex justify-between items-center">
                <span class="text-sm">${c.datasourceName || '数据源' + c.datasourceId}</span>
                <span class="text-xs px-2 py-0.5 rounded ${c.status === 'SUCCESS' ? 'bg-emerald-500/20 text-emerald-400' : 'bg-rose-500/20 text-rose-400'}">${c.status || '-'}</span>
            </div>
            <div class="text-xs text-slate-500 mt-1">${new Date(c.createdAt || Date.now()).toLocaleString()}</div>
            <div class="text-xs text-slate-400 mt-1">采集 ${c.tableCount || c.collectedTableCount || 0} 个表</div>
        </div>
    `).join('');
}
