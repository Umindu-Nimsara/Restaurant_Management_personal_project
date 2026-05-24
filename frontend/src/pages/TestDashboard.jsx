import React, { useState, useEffect } from 'react';
import axios from '../config/axiosConfig';

/**
 * Test Dashboard - Simple version to debug API calls
 */
const TestDashboard = () => {
    const [data, setData] = useState({
        users: [],
        menuItems: [],
        orders: [],
        loading: true,
        error: null
    });

    useEffect(() => {
        console.log('🚀 TestDashboard mounted!');
        fetchData();
    }, []);

    const fetchData = async () => {
        console.log('📡 Starting to fetch data...');
        
        try {
            // Test 1: Fetch users
            console.log('1️⃣ Fetching users...');
            const usersResponse = await axios.get('/users');
            console.log('✅ Users:', usersResponse.data);
            
            // Test 2: Fetch menu items
            console.log('2️⃣ Fetching menu items...');
            const menuResponse = await axios.get('/menu-items');
            console.log('✅ Menu items:', menuResponse.data);
            
            // Test 3: Fetch orders
            console.log('3️⃣ Fetching orders...');
            const ordersResponse = await axios.get('/orders');
            console.log('✅ Orders:', ordersResponse.data);
            
            setData({
                users: usersResponse.data,
                menuItems: menuResponse.data,
                orders: ordersResponse.data,
                loading: false,
                error: null
            });
            
            console.log('🎉 All data fetched successfully!');
        } catch (error) {
            console.error('❌ Error fetching data:', error);
            console.error('Error response:', error.response);
            setData(prev => ({
                ...prev,
                loading: false,
                error: error.message
            }));
        }
    };

    if (data.loading) {
        return <div style={{ padding: '2rem' }}>Loading...</div>;
    }

    if (data.error) {
        return (
            <div style={{ padding: '2rem', color: 'red' }}>
                <h2>Error: {data.error}</h2>
                <button onClick={fetchData}>Retry</button>
            </div>
        );
    }

    return (
        <div style={{ padding: '2rem' }}>
            <h1>Test Dashboard</h1>
            
            <div style={{ marginBottom: '2rem' }}>
                <h2>Users ({data.users.length})</h2>
                <pre>{JSON.stringify(data.users, null, 2)}</pre>
            </div>
            
            <div style={{ marginBottom: '2rem' }}>
                <h2>Menu Items ({data.menuItems.length})</h2>
                <pre>{JSON.stringify(data.menuItems.slice(0, 3), null, 2)}</pre>
            </div>
            
            <div style={{ marginBottom: '2rem' }}>
                <h2>Orders ({data.orders.length})</h2>
                <pre>{JSON.stringify(data.orders, null, 2)}</pre>
            </div>
            
            <button onClick={fetchData}>Refresh Data</button>
        </div>
    );
};

export default TestDashboard;
