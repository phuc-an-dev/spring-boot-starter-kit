Product subtypes (single-table inheritance):

Tour, Ticket, Pass, Musical, Sim — mỗi cái có Admin controller riêng với đầy đủ C/R/U/D
Domain entities:

Entity Admin Controller Public Controller CRUD
User UserAdminController UserController Full
Product ProductAdminController ProductController R/U/D
Booking — BookingController C/R/U
Order OrderManagementController — R/U
Voucher VoucherAdminController VoucherController Full
Review ReviewAdminController ReviewController Full
Inquiry — InquiryController C/R/D
Event EventAdminController EventController Full
Categories CategoriesAdminController CategoriesController Full
City CityAdminController CityController R/U/D
Country — CountryController R
Currency CurrencyAdminController — C/R/U
Role RoleAdminController — C/R/D
IncomeExpense IncomeExpenseAdminController — Full
Pakage PackageAdminController — Full
ShuttleBusTour*    (4 controllers)    — Full
News, Popup, PageSection, Configuration — các public controller R
Bạn muốn làm gì tiếp theo với các entity này?