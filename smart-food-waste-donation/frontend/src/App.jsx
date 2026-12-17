import React, { useCallback, useEffect, useState } from 'react';
import { AlertTriangle, CheckCircle2, Info } from 'lucide-react';
import { api } from './api/client';
import Navbar from './components/Navbar';
import StatsDashboard from './components/StatsDashboard';
import NgoMarketplace from './components/NgoMarketplace';
import DonorPortal from './components/DonorPortal';
import DirectoryRegistry from './components/DirectoryRegistry';

export default function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [donors, setDonors] = useState([]);
  const [ngos, setNgos] = useState([]);
  const [donations, setDonations] = useState([]);
  const [availableDonations, setAvailableDonations] = useState([]);
  const [ngoRequests, setNgoRequests] = useState([]);
  const [stats, setStats] = useState(null);

  const [selectedDonorId, setSelectedDonorId] = useState('');
  const [selectedNgoId, setSelectedNgoId] = useState('');

  const [backendOnline, setBackendOnline] = useState(true);
  const [isRefreshing, setIsRefreshing] = useState(false);
  const [toast, setToast] = useState(null);

  const showToast = useCallback((type, message) => {
    setToast({ type, message });
    setTimeout(() => {
      setToast((current) => (current?.message === message ? null : current));
    }, 4500);
  }, []);

  const loadAllData = useCallback(async () => {
    setIsRefreshing(true);
    try {
      const [donorList, ngoList, allDonations, availableList, statsData] =
        await Promise.all([
          api.getDonors(),
          api.getNgos(),
          api.getAllDonations(),
          api.getAvailableDonations(),
          api.getStatistics(),
        ]);

      setDonors(donorList);
      setNgos(ngoList);
      setDonations(allDonations);
      setAvailableDonations(availableList);
      setStats(statsData);
      setBackendOnline(true);

      setSelectedDonorId((prev) =>
        prev && donorList.some((d) => String(d.id) === String(prev))
          ? prev
          : donorList[0]?.id
          ? String(donorList[0].id)
          : ''
      );

      setSelectedNgoId((prev) =>
        prev && ngoList.some((n) => String(n.id) === String(prev))
          ? prev
          : ngoList[0]?.id
          ? String(ngoList[0].id)
          : ''
      );
    } catch (err) {
      setBackendOnline(false);
      showToast('error', `Backend unreachable: ${err.message}`);
    } finally {
      setIsRefreshing(false);
    }
  }, [showToast]);

  const loadNgoRequests = useCallback(async (ngoId) => {
    if (!ngoId) {
      setNgoRequests([]);
      return;
    }
    try {
      const list = await api.getNgoRequests(ngoId);
      setNgoRequests(list);
    } catch {
      setNgoRequests([]);
    }
  }, []);

  useEffect(() => {
    loadAllData();
  }, [loadAllData]);

  useEffect(() => {
    if (backendOnline && selectedNgoId) {
      loadNgoRequests(selectedNgoId);
    }
  }, [backendOnline, selectedNgoId, loadNgoRequests]);

  const handleRegisterDonor = async (payload) => {
    try {
      const created = await api.registerDonor(payload);
      setSelectedDonorId(String(created.id));
      await loadAllData();
      showToast('success', `Donor "${created.name}" registered successfully.`);
    } catch (err) {
      showToast('error', err.message);
      throw err;
    }
  };

  const handleRegisterNgo = async (payload) => {
    try {
      const created = await api.registerNgo(payload);
      setSelectedNgoId(String(created.id));
      await loadAllData();
      showToast('success', `NGO "${created.name}" registered successfully.`);
    } catch (err) {
      showToast('error', err.message);
      throw err;
    }
  };

  const handlePostDonation = async (payload) => {
    try {
      const created = await api.postDonation(payload);
      await loadAllData();
      showToast('success', `Published "${created.foodName}" (${created.quantityKg} kg).`);
    } catch (err) {
      showToast('error', err.message);
      throw err;
    }
  };

  const handleRequestCollection = async (donationId, payload) => {
    try {
      await api.requestCollection(donationId, payload);
      await Promise.all([loadAllData(), loadNgoRequests(selectedNgoId)]);
      showToast('success', 'Food collection request submitted to donor.');
    } catch (err) {
      showToast('error', err.message);
      throw err;
    }
  };

  const handleUpdateStatus = async (donationId, payload) => {
    try {
      const updated = await api.updateDonationStatus(donationId, payload);
      await Promise.all([loadAllData(), loadNgoRequests(selectedNgoId)]);
      showToast(
        'success',
        `Donation #${updated.id} updated to "${updated.status}".`
      );
    } catch (err) {
      showToast('error', err.message);
    }
  };

  return (
    <div className="app-shell">
      <Navbar
        activeTab={activeTab}
        onTabChange={setActiveTab}
        backendOnline={backendOnline}
        onRefresh={loadAllData}
        isRefreshing={isRefreshing}
      />

      <main className="main-container">
        {!backendOnline && (
          <div className="offline-banner">
            <AlertTriangle size={18} />
            <div>
              <strong>Spring Boot API is offline.</strong> Start MySQL and run{' '}
              <code>mvn spring-boot:run</code> inside <code>backend/</code> on port{' '}
              <code>8080</code>, then click <strong>Sync</strong>.
            </div>
          </div>
        )}

        {toast && (
          <div className={`toast toast-${toast.type}`} role="status">
            {toast.type === 'success' ? (
              <CheckCircle2 size={18} />
            ) : toast.type === 'error' ? (
              <AlertTriangle size={18} />
            ) : (
              <Info size={18} />
            )}
            <span>{toast.message}</span>
          </div>
        )}

        {activeTab === 'dashboard' && (
          <StatsDashboard
            stats={stats}
            donations={donations}
            onNavigate={setActiveTab}
          />
        )}

        {activeTab === 'ngo' && (
          <NgoMarketplace
            ngos={ngos}
            selectedNgoId={selectedNgoId}
            onSelectNgo={setSelectedNgoId}
            availableDonations={availableDonations}
            ngoRequests={ngoRequests}
            onRequestCollection={handleRequestCollection}
            onUpdateStatus={handleUpdateStatus}
            onGoToRegister={() => setActiveTab('directory')}
          />
        )}

        {activeTab === 'donor' && (
          <DonorPortal
            donors={donors}
            selectedDonorId={selectedDonorId}
            onSelectDonor={setSelectedDonorId}
            donations={donations}
            onPostDonation={handlePostDonation}
            onUpdateStatus={handleUpdateStatus}
            onGoToRegister={() => setActiveTab('directory')}
          />
        )}

        {activeTab === 'directory' && (
          <DirectoryRegistry
            donors={donors}
            ngos={ngos}
            onRegisterDonor={handleRegisterDonor}
            onRegisterNgo={handleRegisterNgo}
          />
        )}
      </main>

      <footer className="app-footer">
        <span>
          FoodBridge — Smart Food Waste Management &amp; Donation Platform (Spring Boot + MySQL + React)
        </span>
      </footer>
    </div>
  );
}
