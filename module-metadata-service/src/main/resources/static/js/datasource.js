/**
 * datasource.js - 数据源管理模块
 */

/**
 * 加载数据源列表
 */
async function loadDatasources() {
    const data = await api(`${API_BASE}/datasources`);
    if (!data) return;
    document.getElementById('datasourceTable').innerHTML =
        (Array.isArray(data) ? data : []).map(ds => `
            <tr class="hover:bg-slate-700/30">
                <td class="px-4 py-3 text-sm font-mono">${ds.id || '-'}</td>
                <td class="px-4 py-3 text-sm font-medium">${ds.name || '-'}</td>
                <td class="px-4 py-3 text-sm">${ds.dbType || '-'}</td>
                <td class="px-4 py-3 text-sm text-slate-400 truncate max-w-xs">${ds.jdbcUrl || '-'}</td>
                <td class="px-4 py-3">
                    <span class="px-2 py-1 text-xs rounded-full ${ds.enabled ? 'bg-emerald-500/20 text-emerald-400' : 'bg-slate-600/50 text-slate-400'}">
                        ${ds.enabled ? '启用' : '禁用'}
                    </span>
                </td>
                <td class="px-4 py-3">
                    <div class="flex gap-2">
                        <button onclick="testDatasource('${ds.id}')" class="text-xs px-2 py-1 bg-slate-700 hover:bg-slate-600 rounded transition">测试</button>
                        <button onclick="deleteDatasource('${ds.id}')" class="text-xs px-2 py-1 bg-rose-500/20 hover:bg-rose-500/30 text-rose-400 rounded transition">删除</button>
                    </div>
                </td>
            </tr>
        `).join('') || '<tr><td colspan="6" class="px-4 py-8 text-center text-slate-500">暂无数据源</td></tr>';
}

/**
 * 显示新增数据源模态框
 */
function showAddDatasource() {
    document.getElementById('modalTitle').textContent = '新增数据源';
    document.getElementById('modalContent').innerHTML = `
        <div><label class="block text-sm text-slate-400 mb-1">名称</label><input type="text" id="dsName" class="w-full bg-slate-700 border border-slate-600 rounded-lg px-3 py-2" placeholder="MySQL数据源"></div>
        <div><label class="block text-sm text-slate-400 mb-1">类型</label><select id="dsType" class="w-full bg-slate-700 border border-slate-600 rounded-lg px-3 py-2"><option value="MySQL">MySQL</option><option value="PostgreSQL">PostgreSQL</option><option value="SQLServer">SQLServer</option><option value="SQLite">SQLite</option></select></div>
        <div><label class="block text-sm text-slate-400 mb-1">JDBC URL</label><input type="text" id="dsUrl" class="w-full bg-slate-700 border border-slate-600 rounded-lg px-3 py-2" placeholder="jdbc:mysql://localhost:3306/mydb"></div>
        <div><label class="block text-sm text-slate-400 mb-1">用户名</label><input type="text" id="dsUser" class="w-full bg-slate-700 border border-slate-600 rounded-lg px-3 py-2"></div>
        <div><label class="block text-sm text-slate-400 mb-1">密码</label><input type="password" id="dsPass" class="w-full bg-slate-700 border border-slate-600 rounded-lg px-3 py-2"></div>
        <button onclick="saveDatasource()" class="w-full py-2 bg-cyan-600 hover:bg-cyan-500 rounded-lg font-medium transition">保存</button>
    `;
    document.getElementById('modal').classList.remove('hidden');
    document.getElementById('modal').classList.add('flex');
}

/**
 * 保存数据源
 */
async function saveDatasource() {
    const data = {
        name: document.getElementById('dsName').value,
        dbType: document.getElementById('dsType').value,
        jdbcUrl: document.getElementById('dsUrl').value,
        username: document.getElementById('dsUser').value,
        password: document.getElementById('dsPass').value
    };
    const result = await api(`${API_BASE}/datasources`, { method: 'POST', body: JSON.stringify(data) });
    if (result) {
        closeModal();
        loadDatasources();
        refreshStats();
    }
}

/**
 * 测试数据源连接
 */
async function testDatasource(id) {
    showToast('正在测试连接...', 'loading');
    const result = await api(`${API_BASE}/datasources/${id}/test`, { method: 'POST' });
    if (result?.success) {
        showToast('连接成功!', 'success');
    } else {
        showToast('连接失败: ' + (result?.message || '未知错误'), 'error');
    }
}

/**
 * 删除数据源
 */
async function deleteDatasource(id) {
    if (!confirm('确定删除?')) return;
    await api(`${API_BASE}/datasources/${id}`, { method: 'DELETE' });
    loadDatasources();
    refreshStats();
}
