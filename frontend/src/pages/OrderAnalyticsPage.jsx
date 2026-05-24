import React, { useState, useEffect, useCallback } from 'react';
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    BarElement,
    LineElement,
    PointElement,
    ArcElement,
    Title,
    Tooltip,
    Legend,
    Filler
} from 'chart.js';
import { Bar, Line, Doughnut } from 'react-chartjs-2';
import { getOrderAnalytics, getOrderStatistics, formatCurrency } from '../services/orderService';
import './OrderAnalyticsPage.css';

// Register Chart.js components
ChartJS.register(
    CategoryScale, LinearScale, BarElement, LineElement,
    PointElement, ArcElement, Title, Tooltip, Legend, Filler
);

const CHART_COLORS = {
    purple: 'rgba(167, 139, 250, 1)',
    purpleT: 'rgba(167, 139, 250, 0.25)',
    cyan: 'rgba(103, 232, 249, 1)',
    cyanT: 'rgba(103, 232, 249, 0.25)',
    green: 'rgba(52, 211, 153, 1)',
    greenT: 'rgba(52, 211, 153, 0.25)',
    amber: 'rgba(251, 191, 36, 1)',
    amberT: 'rgba(251, 191, 36, 0.18)',
    rose: 'rgba(251, 113, 133, 1)',
    roseT: 'rgba(251, 113, 133, 0.2)',
    blue: 'rgba(96, 165, 250, 1)',
};

const STATUS_COLORS = {
    pending: '#f59e0b',
    cooking: '#3b82f6',
    served: '#10b981',
    paid: '#8b5cf6',
    cancelled: '#ef4444',
};

const defaultChartOptions = (title) => ({
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
        legend: {
            labels: { color: '#94a3b8', font: { family: 'Inter', size: 12 } }
        },
        title: {
            display: !!title,
            text: title,
            color: '#e2e8f0',
            font: { family: 'Inter', size: 14, weight: '600' },
            padding: { bottom: 16 }
        },
        tooltip: {
            backgroundColor: 'rgba(15, 12, 41, 0.95)',
            titleColor: '#e2e8f0',
            bodyColor: '#94a3b8',
            borderColor: 'rgba(167,139,250,0.3)',
            borderWidth: 1,
            padding: 12,
        }
    },
    scales: {
        x: {
            grid: { color: 'rgba(255,255,255,0.05)' },
            ticks: { color: '#64748b', font: { size: 11 } }
        },
        y: {
            grid: { color: 'rgba(255,255,255,0.06)' },
            ticks: { color: '#64748b', font: { size: 11 } },
            beginAtZero: true
        }
    }
});

const OrderAnalyticsPage = () => {
    const [period, setPeriod] = useState('daily');
    const [selectedDate, setSelectedDate] = useState(
        new Date().toISOString().split('T')[0]
    );
    const [startDate, setStartDate] = useState('');
    const [endDate, setEndDate] = useState('');
    const [analytics, setAnalytics] = useState(null);
    const [statistics, setStatistics] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    const loadData = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const [analyticsRes, statsRes] = await Promise.all([
                getOrderAnalytics(
                    period,
                    period === 'daily' ? selectedDate : null,
                    (period !== 'daily' && startDate) ? `${startDate}T00:00:00` : null,
                    (period !== 'daily' && endDate) ? `${endDate}T23:59:59` : null
                ),
                getOrderStatistics()
            ]);
            setAnalytics(analyticsRes.data);
            setStatistics(statsRes.data);
        } catch (err) {
            setError('Failed to load analytics data. Please try again.');
        } finally {
            setLoading(false);
        }
    }, [period, selectedDate, startDate, endDate]);

    useEffect(() => { loadData(); }, [loadData]);

    /* ---- Chart Data ---- */
    const revenueChartData = () => {
        const breakdown = analytics?.dailyRevenue || analytics?.weeklyRevenue || analytics?.monthlyRevenue || {};
        const labels = Object.keys(breakdown);
        const values = Object.values(breakdown).map(Number);

        return {
            labels,
            datasets: [{
                label: 'Revenue ($)',
                data: values,
                backgroundColor: labels.map((_, i) =>
                    i % 2 === 0 ? CHART_COLORS.purpleT : CHART_COLORS.cyanT),
                borderColor: labels.map((_, i) =>
                    i % 2 === 0 ? CHART_COLORS.purple : CHART_COLORS.cyan),
                borderWidth: 2,
                borderRadius: 8,
            }]
        };
    };

    const revenueLineChartData = () => {
        const breakdown = analytics?.dailyRevenue || analytics?.weeklyRevenue || analytics?.monthlyRevenue || {};
        const labels = Object.keys(breakdown);
        const values = Object.values(breakdown).map(Number);

        return {
            labels,
            datasets: [{
                label: 'Revenue Trend',
                data: values,
                borderColor: CHART_COLORS.cyan,
                backgroundColor: CHART_COLORS.cyanT,
                fill: true,
                tension: 0.4,
                pointBackgroundColor: CHART_COLORS.cyan,
                pointRadius: 5,
                pointHoverRadius: 8,
            }]
        };
    };

    const statusDoughnutData = () => ({
        labels: ['Pending', 'Cooking', 'Served', 'Paid', 'Cancelled'],
        datasets: [{
            data: [
                statistics?.pending || 0,
                statistics?.cooking || 0,
                statistics?.served || 0,
                statistics?.paid || 0,
                statistics?.cancelled || 0,
            ],
            backgroundColor: Object.values(STATUS_COLORS).map(c => c + 'cc'),
            borderColor: Object.values(STATUS_COLORS),
            borderWidth: 2,
            hoverOffset: 8,
        }]
    });

    const peakHoursData = () => {
        const hours = analytics?.peakHours || {};
        const allHours = Array.from({ length: 24 }, (_, h) => h);
        return {
            labels: allHours.map(h => `${String(h).padStart(2, '0')}:00`),
            datasets: [{
                label: 'Orders',
                data: allHours.map(h => hours[h] || 0),
                backgroundColor: allHours.map(h => {
                    const count = hours[h] || 0;
                    const max = Math.max(...Object.values(hours), 1);
                    const alpha = 0.2 + (count / max) * 0.8;
                    return `rgba(167, 139, 250, ${alpha})`;
                }),
                borderColor: CHART_COLORS.purple,
                borderWidth: 1,
                borderRadius: 4,
            }]
        };
    };

    const popularItemsData = () => {
        const items = (analytics?.popularItems || []).slice(0, 8);
        return {
            labels: items.map(i => i.itemName),
            datasets: [{
                label: 'Units Sold',
                data: items.map(i => i.totalQuantity),
                backgroundColor: [
                    CHART_COLORS.purple, CHART_COLORS.cyan, CHART_COLORS.green,
                    CHART_COLORS.amber, CHART_COLORS.rose, CHART_COLORS.blue,
                    'rgba(236,72,153,0.8)', 'rgba(249,115,22,0.8)'
                ],
                borderWidth: 0,
                borderRadius: 8,
            }]
        };
    };

    /* ---- KPI Card ---- */
    const KPICard = ({ icon, label, value, sub, color }) => (
        <div className="kpi-card" style={{ '--accent': color }}>
            <div className="kpi-icon">{icon}</div>
            <div className="kpi-body">
                <div className="kpi-label">{label}</div>
                <div className="kpi-value">{value}</div>
                {sub && <div className="kpi-sub">{sub}</div>}
            </div>
            <div className="kpi-glow" style={{ background: color }} />
        </div>
    );

    if (loading) {
        return (
            <div className="analytics-loading">
                <div className="loading-spinner"></div>
                <h3>Crunching the Numbers...</h3>
                <p>Loading your analytics dashboard</p>
            </div>
        );
    }

    if (error) {
        return (
            <div className="analytics-error">
                <span className="error-icon">⚠️</span>
                <h3>{error}</h3>
                <button onClick={loadData} className="retry-btn">Try Again</button>
            </div>
        );
    }

    const completionRate = analytics?.totalOrders
        ? Math.round((analytics.completedOrders / analytics.totalOrders) * 100)
        : 0;

    return (
        <div className="analytics-page">

            {/* Header */}
            <div className="analytics-header">
                <div>
                    <h1 className="analytics-title">
                        <span>📊</span> Order Analytics
                    </h1>
                    <p className="analytics-subtitle">
                        Revenue insights & operational metrics
                    </p>
                </div>
                <button className="analytics-refresh" onClick={loadData}>
                    🔃 Refresh
                </button>
            </div>

            {/* Period Selector */}
            <div className="period-bar">
                <div className="period-tabs">
                    {['daily', 'weekly', 'monthly'].map(p => (
                        <button
                            key={p}
                            className={`period-tab ${period === p ? 'active' : ''}`}
                            onClick={() => setPeriod(p)}
                        >
                            {p.charAt(0).toUpperCase() + p.slice(1)}
                        </button>
                    ))}
                </div>

                <div className="date-controls">
                    {period === 'daily' ? (
                        <div className="date-field">
                            <label>Date</label>
                            <input
                                type="date"
                                value={selectedDate}
                                onChange={e => setSelectedDate(e.target.value)}
                            />
                        </div>
                    ) : (
                        <>
                            <div className="date-field">
                                <label>From</label>
                                <input type="date" value={startDate} onChange={e => setStartDate(e.target.value)} />
                            </div>
                            <div className="date-field">
                                <label>To</label>
                                <input type="date" value={endDate} onChange={e => setEndDate(e.target.value)} />
                            </div>
                        </>
                    )}
                    <button className="apply-period-btn" onClick={loadData}>Apply</button>
                </div>
            </div>

            {/* KPI Row */}
            <div className="kpi-grid">
                <KPICard
                    icon="💰" label="Total Revenue" color="rgba(52,211,153,0.4)"
                    value={formatCurrency(analytics?.totalRevenue || 0)}
                    sub={`Avg ${formatCurrency(analytics?.averageOrderValue || 0)} / order`}
                />
                <KPICard
                    icon="📦" label="Total Orders" color="rgba(167,139,250,0.4)"
                    value={analytics?.totalOrders || 0}
                    sub={`${completionRate}% completion rate`}
                />
                <KPICard
                    icon="✅" label="Completed" color="rgba(103,232,249,0.4)"
                    value={analytics?.completedOrders || 0}
                    sub="Orders paid"
                />
                <KPICard
                    icon="❌" label="Cancelled" color="rgba(251,113,133,0.4)"
                    value={analytics?.cancelledOrders || 0}
                    sub={analytics?.totalOrders
                        ? `${Math.round((analytics.cancelledOrders / analytics.totalOrders) * 100)}% cancellation`
                        : '—'}
                />
                <KPICard
                    icon="⏳" label="Active Now" color="rgba(251,191,36,0.4)"
                    value={(statistics?.pending || 0) + (statistics?.cooking || 0) + (statistics?.served || 0)}
                    sub={`${statistics?.pending || 0} pending · ${statistics?.cooking || 0} cooking`}
                />
            </div>

            {/* Charts Row 1 */}
            <div className="charts-row">
                {/* Revenue Bar */}
                <div className="chart-card chart-lg">
                    <h3 className="chart-title">📈 Revenue by Period</h3>
                    <div className="chart-canvas-wrapper">
                        <Bar
                            data={revenueChartData()}
                            options={{
                                ...defaultChartOptions(),
                                plugins: {
                                    ...defaultChartOptions().plugins,
                                    tooltip: {
                                        ...defaultChartOptions().plugins.tooltip,
                                        callbacks: {
                                            label: ctx => ` $${ctx.raw.toFixed(2)}`
                                        }
                                    }
                                }
                            }}
                        />
                    </div>
                </div>

                {/* Status Doughnut */}
                <div className="chart-card chart-sm">
                    <h3 className="chart-title">🔵 Order Status Mix</h3>
                    <div className="chart-canvas-wrapper doughnut-wrapper">
                        <Doughnut
                            data={statusDoughnutData()}
                            options={{
                                responsive: true,
                                maintainAspectRatio: false,
                                plugins: {
                                    legend: {
                                        position: 'bottom',
                                        labels: {
                                            color: '#94a3b8',
                                            padding: 12,
                                            boxWidth: 12,
                                            font: { size: 12, family: 'Inter' }
                                        }
                                    },
                                    tooltip: {
                                        backgroundColor: 'rgba(15,12,41,0.95)',
                                        titleColor: '#e2e8f0',
                                        bodyColor: '#94a3b8',
                                        borderColor: 'rgba(167,139,250,0.3)',
                                        borderWidth: 1,
                                    }
                                },
                                cutout: '65%',
                            }}
                        />
                    </div>
                    {/* Status Legend */}
                    <div className="status-mini-legend">
                        {Object.entries({
                            Pending: statistics?.pending || 0,
                            Cooking: statistics?.cooking || 0,
                            Served: statistics?.served || 0,
                            Paid: statistics?.paid || 0,
                            Cancelled: statistics?.cancelled || 0,
                        }).map(([label, count]) => (
                            <div key={label} className="mini-legend-item">
                                <span
                                    className="mini-dot"
                                    style={{ background: STATUS_COLORS[label.toLowerCase()] }}
                                />
                                <span className="mini-label">{label}</span>
                                <span className="mini-count">{count}</span>
                            </div>
                        ))}
                    </div>
                </div>
            </div>

            {/* Charts Row 2 */}
            <div className="charts-row">
                {/* Revenue Trend Line */}
                <div className="chart-card chart-md">
                    <h3 className="chart-title">📉 Revenue Trend</h3>
                    <div className="chart-canvas-wrapper">
                        <Line
                            data={revenueLineChartData()}
                            options={{
                                ...defaultChartOptions(),
                                plugins: {
                                    ...defaultChartOptions().plugins,
                                    tooltip: {
                                        ...defaultChartOptions().plugins.tooltip,
                                        callbacks: {
                                            label: ctx => ` $${ctx.raw.toFixed(2)}`
                                        }
                                    }
                                }
                            }}
                        />
                    </div>
                </div>

                {/* Peak Hours */}
                <div className="chart-card chart-md">
                    <h3 className="chart-title">⏰ Peak Hours</h3>
                    <div className="chart-canvas-wrapper">
                        <Bar
                            data={peakHoursData()}
                            options={{
                                ...defaultChartOptions(),
                                scales: {
                                    x: {
                                        grid: { display: false },
                                        ticks: {
                                            color: '#64748b',
                                            maxTicksLimit: 12,
                                            font: { size: 10 }
                                        }
                                    },
                                    y: {
                                        grid: { color: 'rgba(255,255,255,0.05)' },
                                        ticks: { color: '#64748b', stepSize: 1 },
                                        beginAtZero: true
                                    }
                                }
                            }}
                        />
                    </div>
                </div>
            </div>

            {/* Popular Items */}
            <div className="charts-row single">
                <div className="chart-card chart-full">
                    <h3 className="chart-title">🏆 Most Popular Items (Top 8)</h3>
                    <div className="popular-layout">
                        {/* Horizontal Bar */}
                        <div className="popular-chart-area">
                            <Bar
                                data={popularItemsData()}
                                options={{
                                    indexAxis: 'y',
                                    responsive: true,
                                    maintainAspectRatio: false,
                                    plugins: {
                                        legend: { display: false },
                                        tooltip: {
                                            backgroundColor: 'rgba(15,12,41,0.95)',
                                            titleColor: '#e2e8f0',
                                            bodyColor: '#94a3b8',
                                            borderColor: 'rgba(167,139,250,0.3)',
                                            borderWidth: 1,
                                            callbacks: {
                                                label: ctx => ` ${ctx.raw} units sold`
                                            }
                                        }
                                    },
                                    scales: {
                                        y: {
                                            grid: { display: false },
                                            ticks: { color: '#e2e8f0', font: { size: 12, weight: '500' } }
                                        },
                                        x: {
                                            grid: { color: 'rgba(255,255,255,0.05)' },
                                            ticks: { color: '#64748b', stepSize: 1 },
                                            beginAtZero: true
                                        }
                                    }
                                }}
                            />
                        </div>

                        {/* Ranked List */}
                        <div className="popular-ranked-list">
                            {(analytics?.popularItems || []).slice(0, 8).map((item, i) => (
                                <div key={item.menuItemId || i} className="ranked-item">
                                    <span className={`rank-badge rank-${i + 1}`}>#{i + 1}</span>
                                    <div className="ranked-info">
                                        <span className="ranked-name">{item.itemName}</span>
                                        <div className="ranked-bar-wrap">
                                            <div
                                                className="ranked-bar"
                                                style={{
                                                    width: `${(item.totalQuantity / (analytics.popularItems[0]?.totalQuantity || 1)) * 100}%`,
                                                }}
                                            />
                                        </div>
                                    </div>
                                    <div className="ranked-stats">
                                        <span className="ranked-qty">{item.totalQuantity} sold</span>
                                        <span className="ranked-rev">{formatCurrency(item.totalRevenue)}</span>
                                    </div>
                                </div>
                            ))}
                            {(!analytics?.popularItems || analytics.popularItems.length === 0) && (
                                <div className="no-items">No item data for this period</div>
                            )}
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default OrderAnalyticsPage;
