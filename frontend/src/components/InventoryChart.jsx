import React from 'react';
import { Line } from 'react-chartjs-2';
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend,
    Filler,
} from 'chart.js';

// Register Chart.js components
ChartJS.register(
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    Title,
    Tooltip,
    Legend,
    Filler
);

/**
 * InventoryChart Component
 * 
 * Displays monthly usage and wastage chart using Chart.js
 * 
 * Props:
 * - monthlyData: Array of monthly report data
 */
const InventoryChart = ({ monthlyData }) => {
    // Prepare chart data
    const chartData = {
        labels: monthlyData.map((item) => item.ingredientName),
        datasets: [
            {
                label: 'Usage',
                data: monthlyData.map((item) => item.usage),
                borderColor: 'rgb(59, 130, 246)',
                backgroundColor: 'rgba(59, 130, 246, 0.1)',
                fill: true,
                tension: 0.4,
            },
            {
                label: 'Wastage',
                data: monthlyData.map((item) => item.wastage),
                borderColor: 'rgb(239, 68, 68)',
                backgroundColor: 'rgba(239, 68, 68, 0.1)',
                fill: true,
                tension: 0.4,
            },
        ],
    };

    const options = {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
            legend: {
                position: 'top',
            },
            title: {
                display: true,
                text: 'Monthly Usage vs Wastage',
                font: {
                    size: 16,
                    weight: 'bold',
                },
            },
            tooltip: {
                callbacks: {
                    label: function (context) {
                        let label = context.dataset.label || '';
                        if (label) {
                            label += ': ';
                        }
                        if (context.parsed.y !== null) {
                            label += context.parsed.y.toFixed(2);
                        }
                        return label;
                    },
                },
            },
        },
        scales: {
            y: {
                beginAtZero: true,
                title: {
                    display: true,
                    text: 'Quantity',
                },
            },
            x: {
                title: {
                    display: true,
                    text: 'Ingredients',
                },
            },
        },
    };

    return (
        <div className="bg-white rounded-lg shadow-lg p-6">
            <div className="h-96">
                <Line data={chartData} options={options} />
            </div>
        </div>
    );
};

export default InventoryChart;
