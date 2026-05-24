import React, { useState, useEffect } from 'react';
import supplierService from '../services/supplierService';
import './SuppliersPage.css';

const SuppliersPage = () => {
    const [suppliers, setSuppliers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [showModal, setShowModal] = useState(false);
    const [editingSupplier, setEditingSupplier] = useState(null);
    const [notification, setNotification] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [statusFilter, setStatusFilter] = useState('');
    const [formData, setFormData] = useState({
        companyName: '',
        contactPerson: '',
        email: '',
        phone: '',
        address: '',
        contractStatus: 'ACTIVE',
        notes: '',
    });

    useEffect(() => {
        fetchSuppliers();
    }, []);

    const fetchSuppliers = async () => {
        try {
            setLoading(true);
            const response = await supplierService.getAllSuppliers();
            setSuppliers(response.data || []);
        } catch (error) {
            console.error('Error fetching suppliers:', error);
            showNotif('Failed to load suppliers', 'error');
        } finally {
            setLoading(false);
        }
    };

    const showNotif = (message, type = 'success') => {
        setNotification({ message, type });
        setTimeout(() => setNotification(null), 3000);
    };

    const handleInputChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const openCreateModal = () => {
        setEditingSupplier(null);
        setFormData({
            companyName: '', contactPerson: '', email: '', phone: '',
            address: '', contractStatus: 'ACTIVE', notes: '',
        });
        setShowModal(true);
    };

    const openEditModal = (supplier) => {
        setEditingSupplier(supplier);
        setFormData({
            companyName: supplier.companyName || '',
            contactPerson: supplier.contactPerson || '',
            email: supplier.email || '',
            phone: supplier.phone || '',
            address: supplier.address || '',
            contractStatus: supplier.contractStatus || 'ACTIVE',
            notes: supplier.notes || '',
        });
        setShowModal(true);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            if (editingSupplier) {
                await supplierService.updateSupplier(editingSupplier.id, formData);
                showNotif('Supplier updated successfully!');
            } else {
                await supplierService.createSupplier(formData);
                showNotif('Supplier created successfully!');
            }
            setShowModal(false);
            fetchSuppliers();
        } catch (error) {
            showNotif(error.message || 'Operation failed', 'error');
        }
    };

    const handleDelete = async (id, name) => {
        if (window.confirm(`Are you sure you want to delete "${name}"?`)) {
            try {
                await supplierService.deleteSupplier(id);
                showNotif('Supplier deleted successfully!');
                fetchSuppliers();
            } catch (error) {
                showNotif('Failed to delete supplier', 'error');
            }
        }
    };

    const handleStatusChange = async (id, newStatus) => {
        try {
            await supplierService.updateContractStatus(id, newStatus);
            showNotif('Status updated!');
            fetchSuppliers();
        } catch (error) {
            showNotif('Failed to update status', 'error');
        }
    };

    const filteredSuppliers = suppliers.filter(s => {
        const matchSearch = !searchTerm ||
            (s.companyName || '').toLowerCase().includes(searchTerm.toLowerCase()) ||
            (s.contactPerson || '').toLowerCase().includes(searchTerm.toLowerCase());
        const matchStatus = !statusFilter || s.contractStatus === statusFilter;
        return matchSearch && matchStatus;
    });

    const getStatusBadge = (status) => {
        const colors = {
            ACTIVE: '#4caf50', PENDING: '#ff9800', EXPIRED: '#f44336',
            SUSPENDED: '#9e9e9e', TERMINATED: '#e91e63',
        };
        return (
            <span className="status-badge" style={{ background: colors[status] || '#667eea' }}>
                {status}
            </span>
        );
    };

    return (
        <div className="suppliers-page">
            {notification && (
                <div className={`sp-notification sp-notif-${notification.type}`}>
                    {notification.message}
                </div>
            )}

            <div className="sp-header">
                <div>
                    <h1>📦 Supplier Management</h1>
                    <p>Manage your hotel suppliers and vendors</p>
                </div>
                <button className="sp-add-btn" onClick={openCreateModal}>
                    ➕ Add Supplier
                </button>
            </div>

            <div className="sp-controls">
                <input
                    type="text"
                    placeholder="🔍 Search suppliers..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="sp-search"
                />
                <select
                    value={statusFilter}
                    onChange={(e) => setStatusFilter(e.target.value)}
                    className="sp-filter"
                >
                    <option value="">All Status</option>
                    <option value="ACTIVE">Active</option>
                    <option value="PENDING">Pending</option>
                    <option value="EXPIRED">Expired</option>
                    <option value="SUSPENDED">Suspended</option>
                </select>
            </div>

            {loading ? (
                <div className="sp-loading">
                    <div className="sp-spinner"></div>
                    <p>Loading suppliers...</p>
                </div>
            ) : filteredSuppliers.length === 0 ? (
                <div className="sp-empty">
                    <span>📦</span>
                    <h3>No Suppliers Found</h3>
                    <p>Add your first supplier to get started</p>
                    <button onClick={openCreateModal} className="sp-add-btn">➕ Add Supplier</button>
                </div>
            ) : (
                <div className="sp-grid">
                    {filteredSuppliers.map(supplier => (
                        <div key={supplier.id} className="sp-card">
                            <div className="sp-card-header">
                                <div className="sp-card-avatar">
                                    {(supplier.companyName || 'S')[0].toUpperCase()}
                                </div>
                                <div>
                                    <h3>{supplier.companyName}</h3>
                                    <p>{supplier.contactPerson}</p>
                                </div>
                                {getStatusBadge(supplier.contractStatus)}
                            </div>
                            <div className="sp-card-body">
                                {supplier.email && (
                                    <div className="sp-info-row">
                                        <span>📧</span> {supplier.email}
                                    </div>
                                )}
                                {supplier.phone && (
                                    <div className="sp-info-row">
                                        <span>📞</span> {supplier.phone}
                                    </div>
                                )}
                                {supplier.address && (
                                    <div className="sp-info-row">
                                        <span>📍</span> {supplier.address}
                                    </div>
                                )}
                            </div>
                            <div className="sp-card-actions">
                                <button className="sp-btn-edit" onClick={() => openEditModal(supplier)}>
                                    ✏️ Edit
                                </button>
                                <select
                                    className="sp-status-select"
                                    value={supplier.contractStatus}
                                    onChange={(e) => handleStatusChange(supplier.id, e.target.value)}
                                >
                                    <option value="ACTIVE">Active</option>
                                    <option value="PENDING">Pending</option>
                                    <option value="EXPIRED">Expired</option>
                                    <option value="SUSPENDED">Suspended</option>
                                </select>
                                <button className="sp-btn-delete" onClick={() => handleDelete(supplier.id, supplier.companyName)}>
                                    🗑️
                                </button>
                            </div>
                        </div>
                    ))}
                </div>
            )}

            {/* Modal */}
            {showModal && (
                <div className="sp-modal-overlay" onClick={() => setShowModal(false)}>
                    <div className="sp-modal" onClick={(e) => e.stopPropagation()}>
                        <div className="sp-modal-header">
                            <h2>{editingSupplier ? '✏️ Edit Supplier' : '➕ Add Supplier'}</h2>
                            <button className="sp-modal-close" onClick={() => setShowModal(false)}>✕</button>
                        </div>
                        <form onSubmit={handleSubmit} className="sp-form">
                            <div className="sp-form-grid">
                                <div className="sp-form-group">
                                    <label>Company Name *</label>
                                    <input name="companyName" value={formData.companyName}
                                        onChange={handleInputChange} required placeholder="Enter company name" />
                                </div>
                                <div className="sp-form-group">
                                    <label>Contact Person *</label>
                                    <input name="contactPerson" value={formData.contactPerson}
                                        onChange={handleInputChange} required placeholder="Contact person name" />
                                </div>
                                <div className="sp-form-group">
                                    <label>Email</label>
                                    <input name="email" type="email" value={formData.email}
                                        onChange={handleInputChange} placeholder="supplier@email.com" />
                                </div>
                                <div className="sp-form-group">
                                    <label>Phone</label>
                                    <input name="phone" value={formData.phone}
                                        onChange={handleInputChange} placeholder="+94 77 123 4567" />
                                </div>
                                <div className="sp-form-group sp-full-width">
                                    <label>Address</label>
                                    <input name="address" value={formData.address}
                                        onChange={handleInputChange} placeholder="Full address" />
                                </div>
                                <div className="sp-form-group">
                                    <label>Contract Status</label>
                                    <select name="contractStatus" value={formData.contractStatus}
                                        onChange={handleInputChange}>
                                        <option value="ACTIVE">Active</option>
                                        <option value="PENDING">Pending</option>
                                        <option value="EXPIRED">Expired</option>
                                        <option value="SUSPENDED">Suspended</option>
                                    </select>
                                </div>
                                <div className="sp-form-group sp-full-width">
                                    <label>Notes</label>
                                    <textarea name="notes" value={formData.notes}
                                        onChange={handleInputChange} placeholder="Additional notes..." rows="3" />
                                </div>
                            </div>
                            <div className="sp-form-actions">
                                <button type="button" className="sp-btn-cancel" onClick={() => setShowModal(false)}>Cancel</button>
                                <button type="submit" className="sp-btn-submit">
                                    {editingSupplier ? 'Update Supplier' : 'Add Supplier'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
};

export default SuppliersPage;
