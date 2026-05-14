package com.example.myapplication.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import com.example.myapplication.data.AppDependencies

object L {
    private val vi = mapOf(
        "app_name" to "Quản lý chi tiêu",
        "dashboard" to "Trang chủ",
        "reports" to "Báo cáo",
        "savings" to "Tiết kiệm",
        "settings" to "Cài đặt",
        "balance" to "Số dư tháng này",
        "income" to "Thu nhập",
        "expense" to "Chi tiêu",
        "recent_tx" to "Giao dịch gần đây",
        "see_all" to "Xem tất cả",
        "budgets" to "Ngân sách",
        "goals" to "Mục tiêu",
        "scan" to "Quét bill",
        "chatbot" to "Trợ lý AI",
        "no_tx" to "Chưa có giao dịch nào",
        "add_tx" to "Thêm giao dịch",
        "edit_tx" to "Sửa giao dịch",
        "amount" to "Số tiền",
        "category" to "Danh mục",
        "note" to "Ghi chú",
        "date" to "Ngày",
        "save" to "Lưu",
        "delete" to "Xóa",
        "confirm_delete" to "Xác nhận xóa?",
        "cancel" to "Hủy",
        "profile" to "Hồ sơ",
        "edit_profile" to "Chỉnh sửa hồ sơ",
        "password" to "Mật khẩu",
        "change_password" to "Đổi mật khẩu",
        "theme" to "Giao diện",
        "language" to "Ngôn ngữ",
        "currency" to "Tiền tệ",
        "version" to "Phiên bản",
        "privacy" to "Chính sách bảo mật",
        "logout" to "Đăng xuất",
        "welcome" to "Xin chào 👋",
        "all" to "Tất cả",
        "all_tx" to "Tất cả giao dịch",
        "search" to "Tìm kiếm...",
        "no_result" to "Không tìm thấy kết quả",
        "try_another" to "Thử từ khóa khác",
        "today" to "Hôm nay",
        "yesterday" to "Hôm qua",
        "close" to "Đóng",
        "confirm" to "Xác nhận",
        "login" to "Đăng nhập",
        "register" to "Đăng ký",
        "email" to "Email",
        "password_hint" to "Mật khẩu",
        "login_subtitle" to "Nhập email và mật khẩu để tiếp tục",
        "no_account" to "Chưa có tài khoản? ",
        "register_now" to "Đăng ký ngay",
        "app_motto" to "Chi Tiêu Thông Minh",
        "app_desc" to "Quản lý tài chính cá nhân toàn diện",
        "week" to "Tuần",
        "month" to "Tháng",
        "year" to "Năm",
        "final_balance" to "Số dư cuối kỳ",
        "trend" to "Xu hướng chi tiêu",
        "export" to "Xuất báo cáo",
        "no_data" to "Chưa có dữ liệu",
        "balance_good" to "✅ Tốt",
        "balance_low" to "⚠️ Thấp",
        "refresh" to "Làm mới",
        "retry" to "Thử lại"
    )

    private val en = mapOf(
        "app_name" to "Spending App",
        "dashboard" to "Dashboard",
        "reports" to "Reports",
        "savings" to "Savings",
        "settings" to "Settings",
        "balance" to "This month's balance",
        "income" to "Income",
        "expense" to "Expense",
        "recent_tx" to "Recent transactions",
        "see_all" to "See all",
        "budgets" to "Budgets",
        "goals" to "Goals",
        "scan" to "Scan bill",
        "chatbot" to "AI Chatbot",
        "no_tx" to "No transactions yet",
        "add_tx" to "Add Transaction",
        "edit_tx" to "Edit Transaction",
        "amount" to "Amount",
        "category" to "Category",
        "note" to "Note",
        "date" to "Date",
        "save" to "Save",
        "delete" to "Delete",
        "confirm_delete" to "Confirm delete?",
        "cancel" to "Cancel",
        "profile" to "Profile",
        "edit_profile" to "Edit Profile",
        "password" to "Password",
        "change_password" to "Change Password",
        "theme" to "Theme",
        "language" to "Language",
        "currency" to "Currency",
        "version" to "Version",
        "privacy" to "Privacy Policy",
        "logout" to "Logout",
        "welcome" to "Welcome 👋",
        "all" to "All",
        "all_tx" to "All Transactions",
        "search" to "Search...",
        "no_result" to "No results found",
        "try_another" to "Try another keyword",
        "today" to "Today",
        "yesterday" to "Yesterday",
        "close" to "Close",
        "confirm" to "Confirm",
        "login" to "Login",
        "register" to "Register",
        "email" to "Email",
        "password_hint" to "Password",
        "login_subtitle" to "Enter email and password to continue",
        "no_account" to "Don't have an account? ",
        "register_now" to "Register now",
        "app_motto" to "Smart Spending",
        "app_desc" to "Comprehensive personal finance management",
        "week" to "Week",
        "month" to "Month",
        "year" to "Year",
        "final_balance" to "Closing Balance",
        "trend" to "Spending Trend",
        "export" to "Export Report",
        "no_data" to "No data available",
        "balance_good" to "✅ Good",
        "balance_low" to "⚠️ Low",
        "refresh" to "Refresh",
        "retry" to "Retry"
    )

    @Composable
    fun s(key: String): String {
        val settingsStore = remember { AppDependencies.getSettingsStore() }
        val lang = settingsStore.language.collectAsState(initial = "vi").value
        return if (lang == "vi") vi[key] ?: key else en[key] ?: key
    }

    @Composable
    fun isVi(): Boolean {
        val settingsStore = remember { AppDependencies.getSettingsStore() }
        return settingsStore.language.collectAsState(initial = "vi").value == "vi"
    }

    @Composable
    fun translateCategory(name: String?): String {
        if (name == null) return s("all")
        if (!isVi()) return name
        
        return when {
            name.contains("Food", ignoreCase = true) || name.contains("Ăn", ignoreCase = true) -> "Ăn uống"
            name.contains("Transport", ignoreCase = true) || name.contains("Xe", ignoreCase = true) -> "Đi lại"
            name.contains("Shopping", ignoreCase = true) || name.contains("Mua", ignoreCase = true) -> "Mua sắm"
            name.contains("Home", ignoreCase = true) || name.contains("Nhà", ignoreCase = true) -> "Nhà cửa"
            name.contains("Salary", ignoreCase = true) || name.contains("Lương", ignoreCase = true) -> "Tiền lương"
            name.contains("Bill", ignoreCase = true) || name.contains("Điện", ignoreCase = true) -> "Hóa đơn"
            name.contains("Health", ignoreCase = true) || name.contains("Medical", ignoreCase = true) || name.contains("Y tế", ignoreCase = true) -> "Sức khỏe"
            name.contains("Entertain", ignoreCase = true) || name.contains("Game", ignoreCase = true) || name.contains("Giải trí", ignoreCase = true) -> "Giải trí"
            name.contains("Education", ignoreCase = true) || name.contains("Giáo", ignoreCase = true) -> "Học tập"
            else -> name
        }
    }
}
