import { useState, useEffect, useRef } from "react";
import {
  getTransactionHistory,
  type Transaction,
} from "@/service/payment.service";
import { socketIOService } from "@/utils/websocket";
import type { PaymentStatusUpdate } from "@/types/payment.type";
// import { getCurrentUserId } from "@/utils/userUtils";

import {
  CreditCard,
  CheckCircle,
  Clock,
  XCircle,
  Calendar,
  Package,
  DollarSign,
  Filter,
  Search,
  X,
  CreditCard as PaymentIcon,
} from "lucide-react";
import Loading from "@/common/Loading";
import Pagination from "@/common/Pagination";

const PaymentHistory = () => {
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [loading, setLoading] = useState(true);
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [pageSize, setPageSize] = useState(10);

  // Search and filter states
  const [searchTerm, setSearchTerm] = useState("");
  const [statusFilter, setStatusFilter] = useState("");
  const [paymentMethodFilter, setPaymentMethodFilter] = useState("");
  const [packageNameFilter, setPackageNameFilter] = useState("");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [minAmount, setMinAmount] = useState("");
  const [maxAmount, setMaxAmount] = useState("");
  const [sortBy, setSortBy] = useState("createdAt");
  const [sortDir, setSortDir] = useState("desc");
  const [showFilters, setShowFilters] = useState(false);
  const [updatingTransactions, setUpdatingTransactions] = useState<Set<string>>(
    new Set()
  );

  const searchTimeout = useRef<NodeJS.Timeout | null>(null);

  // Debounced search effect
  useEffect(() => {
    if (searchTimeout.current) clearTimeout(searchTimeout.current);
    searchTimeout.current = setTimeout(() => {
      setCurrentPage(1);
      fetchTransactions();
    }, 400);
  }, [
    searchTerm,
    statusFilter,
    paymentMethodFilter,
    packageNameFilter,
    startDate,
    endDate,
    minAmount,
    maxAmount,
    sortBy,
    sortDir,
  ]);

  // Pagination effect
  useEffect(() => {
    fetchTransactions();
  }, [currentPage, pageSize]);

  // WebSocket payment status update listener
  useEffect(() => {
    console.log(
      "[PaymentHistory] 🔌 Setting up WebSocket payment status listener"
    );

    const handlePaymentStatusUpdate = (paymentUpdate: PaymentStatusUpdate) => {
      console.log(
        "[PaymentHistory] 🔄 Payment status update received:",
        paymentUpdate
      );
      console.log(
        "[PaymentHistory] 🔍 Current transactions count:",
        transactions.length
      );
      console.log(
        "[PaymentHistory] 🔍 Current transactions:",
        transactions.map((t) => ({
          id: t.id,
          paymentGatewayId: t.paymentGatewayId,
          status: t.status,
        }))
      );

      // Add visual feedback for updating transaction
      setUpdatingTransactions((prev) =>
        new Set(prev).add(paymentUpdate.paymentId)
      );

      setTransactions((prevTransactions) => {
        return prevTransactions.map((transaction) => {
          // Check if this is the transaction that needs updating
          console.log(
            `[PaymentHistory] 🔍 Checking transaction: ${transaction.paymentGatewayId} vs ${paymentUpdate.paymentId}`
          );
          if (transaction.paymentGatewayId === paymentUpdate.paymentId) {
            console.log(
              `[PaymentHistory] ✅ Found matching transaction: ${transaction.paymentGatewayId}: ${transaction.status} -> ${paymentUpdate.status}`
            );

            // Toast notification disabled - user requested to hide it
            // const statusEmoji =
            //   paymentUpdate.status === "COMPLETED"
            //     ? "✅"
            //     : paymentUpdate.status === "FAILED"
            //     ? "❌"
            //     : paymentUpdate.status === "PENDING"
            //     ? "⏳"
            //     : "🔄";

            // // Create a simple toast notification
            // const toast = document.createElement("div");
            // toast.className = `fixed top-4 right-4 z-50 p-4 rounded-lg shadow-lg text-white font-medium transition-all duration-300 transform translate-x-full ${
            //   paymentUpdate.status === "COMPLETED"
            //     ? "bg-green-500"
            //     : paymentUpdate.status === "FAILED"
            //     ? "bg-red-500"
            //     : paymentUpdate.status === "PENDING"
            //     ? "bg-yellow-500"
            //     : "bg-blue-500"
            // }`;
            // toast.innerHTML = `
            //                 <div class="flex items-center gap-2">
            //                 <span>${statusEmoji}</span>
            //                 <span>Payment ${paymentUpdate.paymentId.slice(
            //                   -8
            //                 )} updated to ${paymentUpdate.status}</span>
            //             </div>
            //         `;
            // document.body.appendChild(toast);

            // // Animate in
            // setTimeout(() => {
            //   toast.classList.remove("translate-x-full");
            // }, 100);

            // // Remove toast after 4 seconds
            // setTimeout(() => {
            //   toast.classList.add("translate-x-full");
            //   setTimeout(() => {
            //     document.body.removeChild(toast);
            //   }, 300);
            // }, 4000);

            return {
              ...transaction,
              status: paymentUpdate.status,
              transactionId:
                paymentUpdate.transactionId || transaction.transactionId,
              updatedAt: paymentUpdate.updatedAt,
              // Update other fields if needed
              description: paymentUpdate.description,
              packageName: paymentUpdate.packageName,
              amount: paymentUpdate.amount,
              currency: paymentUpdate.currency,
            };
          }
          return transaction;
        });
      });

      // Remove visual feedback after 3 seconds
      setTimeout(() => {
        setUpdatingTransactions((prev) => {
          const newSet = new Set(prev);
          newSet.delete(paymentUpdate.paymentId);
          return newSet;
        });
      }, 3000);
    };

    // Subscribe to payment status updates
    console.log("[PaymentHistory] 📡 Subscribing to payment status updates");
    socketIOService.onPaymentStatusUpdate(handlePaymentStatusUpdate);

    // Cleanup on unmount
    return () => {
      console.log("[PaymentHistory] 🧹 Cleaning up payment status listener");
      socketIOService.offPaymentStatusUpdate();
    };
  }, []); // Keep empty dependency array

  const fetchTransactions = async () => {
    try {
      setLoading(true);
      const response = await getTransactionHistory(
        currentPage - 1, // Convert to 0-based for API
        pageSize,
        searchTerm,
        statusFilter,
        paymentMethodFilter,
        packageNameFilter,
        startDate,
        endDate,
        minAmount ? parseFloat(minAmount) : undefined,
        maxAmount ? parseFloat(maxAmount) : undefined,
        sortBy,
        sortDir
      );
      setTransactions(response.data.content);
      setTotalPages(response.data.totalPages);
      setTotalElements(response.data.totalElements);
    } catch {
      // Không sử dụng mock data, để trống để hiển thị "no payment history"
      setTransactions([]);
      setTotalPages(0);
      setTotalElements(0);
    } finally {
      setLoading(false);
      console.log("🏁 fetchTransactions completed");
    }
  };

  const clearFilters = () => {
    setSearchTerm("");
    setStatusFilter("");
    setPaymentMethodFilter("");
    setPackageNameFilter("");
    setStartDate("");
    setEndDate("");
    setMinAmount("");
    setMaxAmount("");
    setSortBy("createdAt");
    setSortDir("desc");
    setCurrentPage(1);
  };

  const handlePageChange = (page: number) => {
    setCurrentPage(page);
  };

  const handlePageSizeChange = (newSize: number) => {
    setPageSize(newSize);
    setCurrentPage(1);
  };

  const hasActiveFilters =
    searchTerm ||
    statusFilter ||
    paymentMethodFilter ||
    packageNameFilter ||
    startDate ||
    endDate ||
    minAmount ||
    maxAmount ||
    sortBy !== "createdAt" ||
    sortDir !== "desc";

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString("vi-VN", {
      year: "numeric",
      month: "long",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const formatCurrency = (amount: number, currency: string) => {
    return new Intl.NumberFormat("vi-VN", {
      style: "currency",
      currency: currency,
    }).format(amount);
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case "COMPLETED":
        return <CheckCircle className="w-5 h-5 text-green-500" />;
      case "PENDING":
        return <Clock className="w-5 h-5 text-yellow-500" />;
      case "FAILED":
        return <XCircle className="w-5 h-5 text-red-500" />;
      default:
        return <Clock className="w-5 h-5 text-gray-500" />;
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case "COMPLETED":
        return "bg-green-100 text-green-800 border-green-200";
      case "PENDING":
        return "bg-yellow-100 text-yellow-800 border-yellow-200";
      case "FAILED":
        return "bg-red-100 text-red-800 border-red-200";
      default:
        return "bg-gray-100 text-gray-800 border-gray-200";
    }
  };

  if (loading) {
    return <Loading />;
  }

  return (
    <div className="flex-1 p-6 md:p-10 bg-gradient-to-br from-indigo-50 via-blue-50 to-purple-50 overflow-auto font-[roboto]">
      <div className="max-w-7xl mx-auto">
        {/* Header */}
        <div className="mb-8">
          <div className="flex items-center gap-4 mb-6">
            <div className="p-4 bg-gradient-to-br from-blue-600 to-purple-600 rounded-2xl shadow-lg">
              <CreditCard className="w-8 h-8 text-white" />
            </div>
            <div>
              <h1 className="text-4xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
                Payment History
              </h1>
              <div className="flex items-center gap-2 mt-1">
                <p className="text-gray-600 text-lg">
                  View all your payment transactions
                </p>
                <div className="flex items-center gap-1 text-xs text-green-600 font-medium bg-green-50 px-2 py-1 rounded-full">
                  <div className="w-2 h-2 bg-green-500 rounded-full animate-pulse"></div>
                  <span>Live Updates</span>
                </div>
              </div>
            </div>
          </div>

          {/* Stats Cards */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div className="bg-white rounded-2xl p-6 shadow-xl border border-gray-100 hover:shadow-2xl transition-all duration-300 transform hover:-translate-y-1">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 font-medium">
                    Total Transactions
                  </p>
                  <p className="text-3xl font-bold text-gray-900">
                    {totalElements}
                  </p>
                </div>
                <div className="p-4 bg-gradient-to-br from-blue-500 to-blue-600 rounded-2xl shadow-lg">
                  <CreditCard className="w-7 h-7 text-white" />
                </div>
              </div>
            </div>

            <div className="bg-white rounded-2xl p-6 shadow-xl border border-gray-100 hover:shadow-2xl transition-all duration-300 transform hover:-translate-y-1">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 font-medium">
                    Successful
                  </p>
                  <p className="text-3xl font-bold text-green-600">
                    {
                      transactions.filter((t) => t.status === "COMPLETED")
                        .length
                    }
                  </p>
                </div>
                <div className="p-4 bg-gradient-to-br from-green-500 to-green-600 rounded-2xl shadow-lg">
                  <CheckCircle className="w-7 h-7 text-white" />
                </div>
              </div>
            </div>

            <div className="bg-white rounded-2xl p-6 shadow-xl border border-gray-100 hover:shadow-2xl transition-all duration-300 transform hover:-translate-y-1">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-600 font-medium">Pending</p>
                  <p className="text-3xl font-bold text-yellow-600">
                    {transactions.filter((t) => t.status === "PENDING").length}
                  </p>
                </div>
                <div className="p-4 bg-gradient-to-br from-yellow-500 to-orange-500 rounded-2xl shadow-lg">
                  <Clock className="w-7 h-7 text-white" />
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Filter Panel */}
        {showFilters && (
          <div className="bg-white rounded-2xl p-6 shadow-xl border border-gray-100 mb-6">
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
              {/* Status Filter */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Status
                </label>
                <select
                  value={statusFilter}
                  onChange={(e) => setStatusFilter(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  <option value="">All Status</option>
                  <option value="COMPLETED">Completed</option>
                  <option value="PENDING">Pending</option>
                  <option value="FAILED">Failed</option>
                </select>
              </div>

              {/* Package Name Filter */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Package
                </label>
                <select
                  value={packageNameFilter}
                  onChange={(e) => setPackageNameFilter(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  <option value="">All Packages</option>
                  <option value="Basic">Basic</option>
                  <option value="Normal">Normal</option>
                  <option value="Premium">Premium</option>
                </select>
              </div>

              {/* Sort By */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Sort By
                </label>
                <select
                  value={sortBy}
                  onChange={(e) => setSortBy(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  <option value="createdAt">Created Date</option>
                  <option value="amount">Amount</option>
                  <option value="status">Status</option>
                  <option value="packageName">Package</option>
                </select>
              </div>

              {/* Start Date */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Start Date
                </label>
                <input
                  type="date"
                  value={startDate}
                  onChange={(e) => setStartDate(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>

              {/* End Date */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  End Date
                </label>
                <input
                  type="date"
                  value={endDate}
                  onChange={(e) => setEndDate(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>

              {/* Min Amount */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Min Amount
                </label>
                <input
                  type="number"
                  placeholder="0"
                  value={minAmount}
                  onChange={(e) => setMinAmount(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>

              {/* Max Amount */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Max Amount
                </label>
                <input
                  type="number"
                  placeholder="∞"
                  value={maxAmount}
                  onChange={(e) => setMaxAmount(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                />
              </div>

              {/* Sort Direction */}
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-2">
                  Sort Direction
                </label>
                <select
                  value={sortDir}
                  onChange={(e) => setSortDir(e.target.value)}
                  className="w-full p-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                >
                  <option value="desc">Descending</option>
                  <option value="asc">Ascending</option>
                </select>
              </div>
            </div>
          </div>
        )}

        {/* Transactions List */}
        <div className="bg-white rounded-2xl shadow-xl overflow-hidden border border-gray-100">
          <div className="p-6 border-b border-gray-200 bg-gradient-to-r from-gray-50 to-white">
            <div className="flex items-center justify-between">
              <h2 className="text-2xl font-bold text-gray-900 flex items-center gap-3">
                <div className="p-2 bg-blue-100 rounded-lg">
                  <CreditCard className="w-5 h-5 text-blue-600" />
                </div>
                Transaction List
              </h2>
              <div className="flex items-center gap-3">
                <div className="relative">
                  <Search className="w-4 h-4 absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400" />
                  <input
                    type="text"
                    placeholder="Search transactions..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                  />
                </div>
                <button
                  onClick={() => setShowFilters(!showFilters)}
                  className={`p-2 border rounded-lg transition-colors flex items-center gap-2 ${
                    showFilters
                      ? "border-blue-500 bg-blue-50 text-blue-600"
                      : "border-gray-300 hover:bg-gray-50 text-gray-600"
                  }`}
                >
                  <Filter className="w-4 h-4" />
                  <span className="text-sm font-medium">Filters</span>
                  {hasActiveFilters && (
                    <div className="w-2 h-2 bg-red-500 rounded-full"></div>
                  )}
                </button>

                {/* Test WebSocket Button (remove in production) */}

                {hasActiveFilters && (
                  <button
                    onClick={clearFilters}
                    className="p-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors text-gray-600"
                    title="Clear all filters"
                  >
                    <X className="w-4 h-4" />
                  </button>
                )}
              </div>
            </div>
          </div>

          {transactions.length === 0 ? (
            <div className="p-12 text-center">
              <div className="w-16 h-16 bg-gray-100 rounded-full flex items-center justify-center mx-auto mb-4">
                <CreditCard className="w-8 h-8 text-gray-400" />
              </div>
              <h3 className="text-lg font-medium text-gray-900 mb-2">
                Không có lịch sử thanh toán
              </h3>
              <p className="text-gray-600">
                Chưa có giao dịch thanh toán nào được thực hiện.
              </p>
            </div>
          ) : (
            <div className="divide-y divide-gray-100">
              {transactions.map((transaction) => (
                <div
                  key={transaction.id}
                  className={`p-6 transition-all duration-300 border-l-4 ${
                    updatingTransactions.has(transaction.paymentGatewayId)
                      ? "bg-gradient-to-r from-green-50 to-blue-50 border-green-500 animate-pulse"
                      : "hover:bg-gradient-to-r hover:from-blue-50 hover:to-indigo-50 border-transparent hover:border-blue-500"
                  }`}
                >
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-4">
                      <div className="p-4 bg-gradient-to-br from-blue-500 to-purple-600 rounded-2xl shadow-lg">
                        <CreditCard className="w-6 h-6 text-white" />
                      </div>

                      <div className="flex-1">
                        <div className="flex items-center gap-3 mb-3">
                          <h3 className="font-bold text-gray-900 text-lg">
                            {transaction.description}
                          </h3>
                          <div className="flex items-center gap-2">
                            <span
                              className={`px-4 py-2 rounded-full text-sm font-semibold border-2 shadow-sm ${getStatusColor(
                                transaction.status
                              )}`}
                            >
                              {transaction.status === "COMPLETED"
                                ? "✅ Completed"
                                : transaction.status === "PENDING"
                                ? "⏳ Pending"
                                : transaction.status === "FAILED"
                                ? "❌ Failed"
                                : transaction.status}
                            </span>
                            {updatingTransactions.has(
                              transaction.paymentGatewayId
                            ) && (
                              <div className="flex items-center gap-1 text-xs text-green-600 font-medium">
                                <div className="w-2 h-2 bg-green-500 rounded-full animate-pulse"></div>
                                <span>Updating...</span>
                              </div>
                            )}
                          </div>
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-12 gap-4 text-sm">
                          <div className="md:col-span-2 flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                            <div className="p-2 bg-blue-100 rounded-lg">
                              <Package className="w-4 h-4 text-blue-600" />
                            </div>
                            <div>
                              <p className="text-gray-500 text-xs font-medium">
                                Service Package
                              </p>
                              <p className="font-semibold text-gray-900">
                                {transaction.packageName}
                              </p>
                            </div>
                          </div>
                          <div className="md:col-span-2 flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                            <div className="p-2 bg-green-100 rounded-lg">
                              <DollarSign className="w-4 h-4 text-green-600" />
                            </div>
                            <div>
                              <p className="text-gray-500 text-xs font-medium">
                                Amount
                              </p>
                              <p className="font-bold text-green-600 text-lg">
                                {formatCurrency(
                                  transaction.amount,
                                  transaction.currency
                                )}
                              </p>
                            </div>
                          </div>
                          <div className="md:col-span-3 flex items-center gap-3 p-3 bg-gray-50 rounded-lg">
                            <div className="p-2 bg-purple-100 rounded-lg">
                              <Calendar className="w-4 h-4 text-purple-600" />
                            </div>
                            <div>
                              <p className="text-gray-500 text-xs font-medium">
                                Created Date
                              </p>
                              <p className="font-semibold text-gray-900">
                                {formatDate(transaction.createdAt)}
                              </p>
                            </div>
                          </div>
                          <div className="md:col-span-2 flex items-center justify-center">
                            {transaction.approvalUrl &&
                              transaction.status === "PENDING" && (
                                <a
                                  href={transaction.approvalUrl}
                                  target="_blank"
                                  rel="noopener noreferrer"
                                  className="px-6 py-3 bg-gradient-to-r from-green-500 to-green-600 text-white rounded-xl hover:from-green-600 hover:to-green-700 transition-all duration-300 shadow-lg hover:shadow-xl transform hover:scale-105 flex items-center gap-3 font-semibold"
                                  title="Continue Payment"
                                >
                                  <PaymentIcon className="w-5 h-5" />
                                  <span className="text-base">Pay Now</span>
                                </a>
                              )}
                          </div>
                          <div className="md:col-span-3 flex items-center justify-center">
                            <div className="text-center">
                              {getStatusIcon(transaction.status)}
                              <p className="text-xs text-gray-500 mt-1">
                                {transaction.status === "COMPLETED"
                                  ? "Success"
                                  : transaction.status === "PENDING"
                                  ? "Processing"
                                  : "Failed"}
                              </p>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Pagination */}
        {transactions.length > 0 && totalPages > 1 && (
          <div className="mt-6 flex justify-between items-center bg-white rounded-2xl p-6 shadow-xl border border-gray-100">
            <div className="flex items-center gap-2">
              <span className="text-sm text-gray-600">Show:</span>
              <select
                value={pageSize}
                onChange={(e) => handlePageSizeChange(Number(e.target.value))}
                className="px-2 py-1 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
              >
                {[5, 10, 20, 50].map((size) => (
                  <option key={size} value={size}>
                    {size}
                  </option>
                ))}
              </select>
            </div>
            <Pagination
              currentPage={currentPage}
              totalPage={totalPages}
              pageSize={pageSize}
              onPageClick={handlePageChange}
            />
          </div>
        )}
      </div>
    </div>
  );
};

export default PaymentHistory;
