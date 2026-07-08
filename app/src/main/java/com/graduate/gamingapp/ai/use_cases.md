# **APEX- Gaming E-Commerce**

Use Cases Documentation

35 Use Cases · Nodejs · PostgreSQL · Android Native

# **Use Case Summary**

This document details all use cases derived from the user stories. Each use case includes preconditions, main flow, alternate flows, exception flows, and postconditions.

| UC-001  Add Product |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in Admin has navigated to Product Management page |
| **Main Flow** | Admin clicks "Add New Product" button System displays product creation form Admin enters product name, slug, description, price, stock, category Admin selects one or more platforms Admin uploads product images and marks one as main Admin sets product status (Active/Inactive) and feature flags (Featured, New Arrival) Admin clicks "Save" System validates all required fields System generates unique slug if needed System saves product to database System displays success message |
| **Exception Flows** | E1: Slug already exists → System shows error, suggests alternative slug E2: Image upload fails → System shows error, allows retry E3: Required fields missing → System highlights missing fields |
| **Postconditions** | Product is saved in database with status Active or Inactive Product appears in admin product list |

| UC-002  Edit Product |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in Product exists in system |
| **Main Flow** | Admin searches or browses for product Admin clicks "Edit" button on product System displays product form pre-filled with current data |

|  | Admin modifies desired fields (name, price, stock, description, images, etc.) Admin clicks "Save Changes" System validates changes System updates product in database System displays success message |
| :---- | :---- |
| **Exception Flows** | E1: New slug conflicts with existing product → System shows error E2: Stock set to negative value → System prevents save, shows error |
| **Postconditions** | Product data is updated in database Changes are immediately visible on customer-facing pages |

| UC-003  Delete Product |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in Product exists in system |
| **Main Flow** | Admin searches for product to delete Admin clicks "Delete" button System displays confirmation dialog with warning Admin confirms deletion System checks if product is in active orders or carts System marks product status as Inactive instead of hard delete System displays success message |
| **Alternate Flows** | A1: Product in active carts/orders → System sets status to Inactive but preserves data for order history |
| **Postconditions** | Product status is set to Inactive Product no longer appears in customer browse/search Historical order data preserved |

| UC-004  Register Account |  |
| :---- | :---- |
| **Actor** | Guest |
| **Preconditions** | User is not logged in User is on registration page |
| **Main Flow** | User enters name, email, password User clicks "Register" System validates email format and password strength System checks if email already exists |

|  | System hashes password System creates new user with role CUSTOMER, isVerified \= false System sends verification email System displays success message System logs user in automatically |
| :---- | :---- |
| **Exception Flows** | E1: Email already exists → System shows error "Email already registered" E2: Weak password → System shows error with password requirements E3: Invalid email format → System highlights email field |
| **Postconditions** | User account created in database User is logged in with an authentication token Verification email sent |

| UC-005  Login |  |
| :---- | :---- |
| **Actor** | Customer / Admin |
| **Preconditions** | User has a registered account User is on login page |
| **Main Flow** | User enters email and password User clicks "Login" System validates credentials against database System generates an authentication token with user ID and role System returns token and user data to frontend Frontend stores token in localStorage System redirects user to appropriate page (admin dashboard or customer home) |
| **Alternate Flows** | A1: User had guest cart → System merges guest cart items into user cart |
| **Exception Flows** | E1: Invalid credentials → System shows error "Invalid email or password" E2: Account not verified → System shows error with resend verification option |
| **Postconditions** | User is logged in The authentication token is stored User session is active |

| UC-006  Reset Password |  |
| :---- | :---- |
| **Actor** | Customer / Admin |
| **Preconditions** | User has registered account User has access to registered email |

| Main Flow | User clicks "Forgot Password" on login page System displays email entry form User enters registered email System validates email exists System generates unique reset token with 1-hour expiry System sends reset link to email User clicks link in email System validates token is not expired System displays new password form User enters new password twice System validates passwords match and meet requirements System hashes new password and updates database System invalidates reset token System displays success message |
| :---- | :---- |
| **Exception Flows** | E1: Email not found → System still shows "If email exists, reset link sent" (security) E2: Token expired → System shows error with option to request new link E3: Passwords don't match → System highlights error |
| **Postconditions** | User password is updated Reset token is invalidated User can log in with new password |

| UC-007  View All Orders (Admin) |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in Admin has navigated to Order Management |
| **Main Flow** | System fetches all orders from database System displays orders in paginated table with: order ID, customer name, date, status, total Admin can sort by date, status, or total Admin clicks on order to view details System displays full order: items, quantities, prices, shipping address, payment method |
| **Postconditions** | Admin has view of all orders No data is modified |

| UC-008  Update Order Status |  |
| :---- | :---- |
| **Actor** | Admin |

| Preconditions | Admin is logged in Order exists in system |
| :---- | :---- |
| **Main Flow** | Admin views order details Admin selects new status from dropdown (Pending → Processing → Shipped → Delivered) Admin clicks "Update Status" System validates status transition is valid System updates order status in database System displays success message System optionally sends status update notification to customer |
| **Exception Flows** | E1: Invalid status transition (e.g., Delivered → Processing) → System prevents update |
| **Postconditions** | Order status is updated Customer sees updated status in order history |

| UC-009  Filter Orders by Status |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in Admin is on Order Management page |
| **Main Flow** | Admin selects status from filter dropdown (Pending, Processing, Shipped, etc.) System queries orders matching selected status System displays filtered results in paginated table Admin can clear filter to see all orders again |
| **Postconditions** | Filtered order list is displayed No data is modified |

| UC-010  Browse Products by Category |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is on website |
| **Main Flow** | Customer clicks on a category (e.g., "PS5 Games") System queries products where category matches and status \= Active System displays products in grid layout with: image, name, price, platform badges, stock status System shows pagination controls if more than 12 products Customer can change sort order (newest, price low-high, price high-low) Customer clicks on product to view details |

| Postconditions | Customer sees relevant products Customer can navigate to product details |
| :---- | :---- |

| UC-011  View Product Details |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Product exists and status \= Active |
| **Main Flow** | Customer clicks on product from browse or search System fetches product with all images, platforms, category, reviews System calculates average rating from approved reviews System displays: image gallery, name, price, description, platforms, stock, rating, reviews Customer can click "Add to Cart" or "Add to Wishlist" Customer can read approved reviews and see rating breakdown |
| **Postconditions** | Customer views complete product information Customer can make purchase decision |

| UC-012  Add to Cart |  |
| :---- | :---- |
| **Actor** | Customer / Guest |
| **Preconditions** | Product is Active and in stock |
| **Main Flow** | User clicks "Add to Cart" from product detail or browse System checks if user has existing cart (by userId or sessionId) If no cart exists, system creates new cart System checks if product already in cart If product exists in cart, system increments quantity If product new, system adds CartItem with quantity \= 1 and priceAtTime \= current price System displays success toast System updates cart badge count |
| **Exception Flows** | E1: Product out of stock → System shows error "Product out of stock" E2: Requested quantity exceeds stock → System shows error with max available |
| **Postconditions** | Product is added to cart Cart count is updated |

| Actor | Customer / Guest |
| :---- | :---- |
| **Preconditions** | User has items in cart User is on cart page |
| **Main Flow** | User changes quantity using \+/- buttons or direct input System validates new quantity against product stock System updates CartItem quantity in database System recalculates cart total in real-time System updates display |
| **Exception Flows** | E1: Quantity exceeds stock → System sets quantity to max available, shows warning E2: Quantity set to 0 → System prompts "Remove item from cart?" |
| **Postconditions** | Cart item quantity is updated Cart total is recalculated |

| UC-014  Remove from Cart |  |
| :---- | :---- |
| **Actor** | Customer / Guest |
| **Preconditions** | User has items in cart |
| **Main Flow** | User clicks "Remove" or sets quantity to 0 System displays confirmation dialog User confirms removal System deletes CartItem from database System recalculates cart total System updates display and cart badge |
| **Postconditions** | Item is removed from cart Cart total is updated |

| UC-015  Merge Guest Cart on Login |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Guest user has items in cart User logs in or registers |
| **Main Flow** | System completes login process System fetches guest cart by sessionId System fetches user cart by userId For each item in guest cart: \- If product exists in user cart, add quantities together |

|  | \- If product not in user cart, transfer item to user cart System validates all quantities against stock System deletes guest cart System displays merged cart |
| :---- | :---- |
| **Exception Flows** | E1: Merged quantity exceeds stock → System caps at max available, shows warning |
| **Postconditions** | Guest cart items merged into user cart Guest cart deleted User sees combined cart |

| UC-016  Complete Checkout (COD) |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Cart has items All items in stock |
| **Main Flow** | Customer clicks "Proceed to Checkout" System displays checkout form: personal info, address, payment method Customer fills in shipping address Customer selects "Cash on Delivery" Customer optionally enters promo code System validates promo code if provided System calculates: totalPrice, discountAmount, finalPrice Customer reviews order summary Customer clicks "Place Order" System validates stock availability one final time System creates Order with status \= PENDING System creates OrderItems with priceAtTime snapshot System copies shipping address to Order snapshot fields System decrements product stock System increments promo code usedCount if applicable System clears cart System displays order confirmation with order ID |
| **Exception Flows** | E1: Product out of stock during final check → System shows error, removes item from cart E2: Invalid promo code → System shows error, allows retry E3: Promo code minimum not met → System shows error with minimum amount |
| **Postconditions** | Order created with status PENDING Cart cleared Stock decremented |

|  | Customer receives order confirmation |
| :---- | :---- |

| UC-017  Complete Checkout (Credit Card) |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Cart has items All items in stock |
| **Main Flow** | Customer completes checkout form and selects "Credit Card" Customer clicks "Place Order" System validates stock and creates Order with status \= PAYMENT\_PENDING System creates OrderItems System calls Stripe API to create PaymentIntent System creates PaymentTransaction with status \= PENDING System returns clientSecret to frontend Frontend redirects customer to Stripe payment form Customer enters card details and submits Stripe processes payment and calls webhook Webhook updates PaymentTransaction status \= SUCCESS Webhook updates Order status \= PENDING Webhook decrements stock System redirects customer to order confirmation |
| **Alternate Flows** | A1: Payment fails → Webhook sets PaymentTransaction.status \= FAILED, Order.status \= PAYMENT\_FAILED. Customer can retry payment. |
| **Exception Flows** | E1: Product out of stock → Order stays in PAYMENT\_PENDING, stock not decremented E2: Payment timeout → System keeps order in PAYMENT\_PENDING, allows retry |
| **Postconditions** | Order created Payment processed Stock decremented on success Customer receives confirmation |

| UC-018  Search Products by Keyword |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is on website |
| **Main Flow** | Customer enters keyword in search bar (e.g., "God of War") Customer presses Enter or clicks Search |

|  | System queries products where name or description contains keyword (case-insensitive) System filters to only Active products System displays results in paginated grid Customer can sort results (newest, name, price) |
| :---- | :---- |
| **Alternate Flows** | A1: No results found → System displays friendly message "No products found for \[keyword\]" |
| **Postconditions** | Customer sees search results Customer can click product to view details |

| UC-019  Filter Products |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is on products page |
| **Main Flow** | Customer opens filter sidebar Customer selects one or more filters: category, platform, price range, in-stock only Customer clicks "Apply Filters" System builds dynamic query using selected filters System returns matching Active products System displays filtered results in paginated grid Customer can clear all filters to reset |
| **Alternate Flows** | A1: No products match filters → System shows "No products match your filters" with clear button |
| **Postconditions** | Customer sees filtered product list Filter state is preserved while browsing |

| UC-020  View Best Sellers |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is on homepage |
| **Main Flow** | System queries OrderItems grouped by product, summing quantities System filters to non-cancelled orders only System orders by total quantity DESC, limits to top 12 System fetches product details for top sellers System displays "Best Sellers" section on homepage |
| **Postconditions** | Customer sees dynamically calculated best-selling products |

| UC-021  View New Arrivals |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is on homepage |
| **Main Flow** | System queries products where isNewArrival \= true and status \= Active System orders by createdAt DESC, limits to 12 System displays "New Arrivals" section on homepage |
| **Postconditions** | Customer sees recently added products |

| UC-022  Submit Product Review |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Customer has purchased the product (verified via OrderItem) |
| **Main Flow** | Customer navigates to purchased product System checks if customer has an OrderItem for this product System displays "Write a Review" button Customer clicks button System displays review form: star rating (1-5), comment Customer selects rating and writes comment Customer clicks "Submit Review" System validates rating is between 1-5 System creates Review with status \= PENDING System links review to OrderItem to prevent duplicates System displays success message "Review submitted for admin approval" |
| **Exception Flows** | E1: Customer already reviewed this OrderItem → System shows error "You already reviewed this product" E2: Customer hasn't purchased product → System hides "Write a Review" button |
| **Postconditions** | Review saved with status PENDING Admin can approve/reject review |

| UC-023  Admin Approve/Reject Review |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in Reviews exist with status PENDING |

| Main Flow | Admin navigates to Review Management System displays all pending reviews with: product name, customer name, rating, comment, date Admin reads review Admin clicks "Approve" or "Reject" If rejecting, admin optionally enters rejection reason System updates Review.status to APPROVED or REJECTED If approved, review appears on product page immediately System displays success message |
| :---- | :---- |
| **Postconditions** | Review status updated Approved reviews visible to customers Average rating recalculated |

| UC-024  View Admin Statistics |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in |
| **Main Flow** | Admin navigates to Dashboard System calculates: total orders, orders per status, total revenue, daily revenue, pending review count System queries top 10 best sellers (from OrderItems) System fetches low-stock products (stock \<= threshold) System displays all metrics with charts and graphs |
| **Postconditions** | Admin sees business overview No data modified |

| UC-025  View Low Stock Alerts |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in |
| **Main Flow** | System queries products where stock \<= threshold (default 5\) System displays alert badge on admin dashboard Admin clicks "Low Stock Alerts" System shows list of products with current stock and threshold Admin can click product to edit and restock |
| **Postconditions** | Admin is aware of low-stock products Admin can take action to restock |

| UC-026  View Customer Order History |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Customer has placed orders |
| **Main Flow** | Customer navigates to "My Orders" in account menu System fetches all orders for customer ordered by createdAt DESC System displays paginated list with: order ID, date, status, total, payment method Customer clicks on order to view details System displays: items, quantities, prices, shipping address, payment method, status timeline |
| **Postconditions** | Customer views order history Customer can track order status |

| UC-027  Add to Wishlist |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Product is Active |
| **Main Flow** | Customer clicks "Add to Wishlist" heart icon on product System checks if product already in wishlist If not, system creates WishlistItem System updates icon to filled heart System displays success toast |
| **Exception Flows** | E1: Product already in wishlist → System shows message "Already in your wishlist" |
| **Postconditions** | Product added to customer wishlist |

| UC-028  Remove from Wishlist |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Product is in wishlist |
| **Main Flow** | Customer clicks filled heart icon or "Remove" button System deletes WishlistItem System updates icon to empty heart System displays success toast |

| Postconditions | Product removed from wishlist |
| :---- | :---- |

| UC-029  Process Credit Card Payment |  |
| :---- | :---- |
| **Actor** | System (Stripe Webhook) |
| **Preconditions** | Order exists with status PAYMENT\_PENDING PaymentTransaction exists with status PENDING |
| **Main Flow** | Stripe sends webhook event to backend (payment\_intent.succeeded or payment\_intent.payment\_failed) System verifies webhook signature System extracts PaymentIntent ID from event System fetches PaymentTransaction by stripePaymentIntentId If payment succeeded: \- System updates PaymentTransaction.status \= SUCCESS, paidAt \= now \- System updates Order.status \= PENDING \- System decrements product stock for all order items \- System increments promo code usedCount if applicable If payment failed: \- System updates PaymentTransaction.status \= FAILED, failureMessage \- System updates Order.status \= PAYMENT\_FAILED \- System does NOT decrement stock System sends 200 OK to Stripe |
| **Exception Flows** | E1: Invalid signature → System rejects webhook, logs security warning E2: PaymentTransaction not found → System logs error, returns 200 to prevent retries |
| **Postconditions** | Payment status updated Order status updated Stock decremented on success |

| UC-030  Create Promo Code |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in |
| **Main Flow** | Admin navigates to Promo Code Management Admin clicks "Create New Code" Admin enters: code, discount type (percentage or fixed), discount value, min order value, max uses, expiry date Admin clicks "Save" System validates code is unique |

|  | System creates PromoCode with source \= MANUAL, isActive \= true System displays success message |
| :---- | :---- |
| **Exception Flows** | E1: Code already exists → System shows error "Code already in use" E2: Percentage \> 100 → System shows error "Percentage must be between 0-100" |
| **Postconditions** | Promo code created and active Customers can use code at checkout |

| UC-031  Apply Promo Code at Checkout |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is at checkout Valid promo code exists |
| **Main Flow** | Customer enters promo code in input field Customer clicks "Apply" System validates: code exists, isActive \= true, not expired, has remaining uses System validates cart total \>= minOrderValue System calculates discount based on type (percentage or fixed) System updates order summary: totalPrice, discountAmount, finalPrice System displays success message with discount amount |
| **Exception Flows** | E1: Code invalid/expired → System shows error "Invalid or expired code" E2: Order total below minimum → System shows error "Minimum order value is \[amount\]" E3: Code usage limit reached → System shows error "Code no longer available" |
| **Postconditions** | Discount applied to order finalPrice recalculated Code will be marked as used after order completion |

| UC-032  Register for Back-in-Stock Notification |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Product is out of stock |
| **Main Flow** | Customer views out-of-stock product System displays "Notify Me When Available" button Customer clicks button System checks if customer already has pending notification for this product |

|  | If not, system creates Notification with type \= BACK\_IN\_STOCK, isSent \= false System displays success message "We'll email you when it's back" |
| :---- | :---- |
| **Alternate Flows** | A1: Customer already registered → System shows "You're already on the waitlist" |
| **Postconditions** | Notification registered When stock \> 0, system sends email to all registered customers |

| UC-033  Submit Return Request |  |
| :---- | :---- |
| **Actor** | Customer |
| **Preconditions** | Customer is logged in Order status is DELIVERED Within return window (e.g., 14 days) |
| **Main Flow** | Customer navigates to order history Customer clicks "Request Return" on delivered order System displays return form: reason dropdown, additional notes Customer selects reason (defective, wrong item, changed mind, etc.) Customer writes notes Customer clicks "Submit Return Request" System creates ReturnRequest with status \= PENDING System displays success message "Return request submitted for admin review" |
| **Exception Flows** | E1: Outside return window → System hides "Request Return" button E2: Already requested return → System shows "Return request already submitted" |
| **Postconditions** | Return request created with status PENDING Admin can review and approve/reject |

| UC-034  Admin Process Return |  |
| :---- | :---- |
| **Actor** | Admin |
| **Preconditions** | Admin is logged in Return request exists with status PENDING |
| **Main Flow** | Admin navigates to Return Management System displays all pending return requests Admin reviews request: customer name, order ID, reason, notes Admin clicks "Approve" or "Reject" If approving, system prompts for refund method If rejecting, admin enters rejection reason System updates ReturnRequest.status to APPROVED or REJECTED |

|  | If approved, system initiates refund process System sends email to customer with decision |
| :---- | :---- |
| **Postconditions** | Return request status updated Customer notified Refund initiated if approved |

| UC-035  Generate Product Slug |  |
| :---- | :---- |
| **Actor** | System |
| **Preconditions** | Admin is creating or editing a product |
| **Main Flow** | Admin enters product name System auto-generates slug: lowercase, replace spaces with hyphens, remove special chars System checks if slug already exists If exists, system appends \-1, \-2, etc. until unique System displays generated slug in form (admin can manually edit) When product is saved, system validates slug uniqueness one final time |
| **Postconditions** | Product has unique, SEO-friendly slug Product accessible via /products/\[slug\] |

