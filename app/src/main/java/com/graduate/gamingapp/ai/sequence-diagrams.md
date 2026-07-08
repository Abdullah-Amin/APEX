# APEX (Gaming E-Commerce) - Sequence Diagrams

## US-005 - Login

```mermaid
sequenceDiagram
    autonumber
    actor User as Customer / Admin
    participant App as Client App (Mobile)
    participant API as Backend Server
    participant DB as Database

    User->>App: Enters email and password
    App->>API: POST /authentication { strategy: 'local', email, password }
    
    %% Database Lookup
    API->>DB: Query user by email
    
    alt User not found
        DB-->>API: No record found
        API-->>App: 401 Unauthorized ("Invalid email or password")
    else User found
        DB-->>API: User record (password_hash, is_verified, role)
        
        %% Verification Check
        alt is_verified == false
            API-->>App: 403 Forbidden ("Account not verified")
        else is_verified == true
            
            %% Password Validation
            API->>API: Verify password hash
            
            alt Password mismatch
                API-->>App: 401 Unauthorized ("Invalid email or password")
            else Password match
                %% Token Generation
                API->>API: Generate stateless authentication token
                API-->>App: 200 OK { token, user: { id, role } }
                
                App->>App: Store token securely
                App-->>User: Redirect to Customer Home / Admin Dashboard
            end
        end
    end
```

## UC-001 Add Product

```mermaid
sequenceDiagram
    autonumber
    actor Admin
    participant App as Client App (Mobile)
    participant API as Backend Server
    participant DB as Database

    Admin->>App: Enters Name (EN/AR), Desc (EN/AR), optional slug, price, stock, & files
    Admin->>App: Clicks "Save"
    App->>API: POST /api/products (Multipart form data)
    
    %% Authorization & Authentication Hooks
    API->>API: Verify token & authorize Admin role
    alt Unauthorized / Not Admin
        API-->>App: 403 Forbidden
    else Authorized
        
        %% Strict Validation Block
        API->>API: Validate required fields (name_en, name_ar, description_en, description_ar, price, stock)
        
        %% File Format Check
        API->>API: Check raw files against supported formats list
        alt Unsupported format detected
            API-->>App: 400 Bad Request ("Invalid file format")
        else Formats Valid
            
            %% Conditional Slug Generation Logic
            alt Admin explicitly provided a slug
                API->>API: Normalize provided slug string
                API->>DB: Check if slug exists
                DB-->>API: Response (Found / Not Found)
                alt Slug already exists
                    API-->>App: 409 Conflict ("Slug already in use")
                end
            else Admin left slug field empty
                API->>API: Generate normalized slug from name_en
                loop Check Uniqueness
                    API->>DB: Check if generated slug exists
                    DB-->>API: Response (Found / Not Found)
                    alt Slug exists
                        API->>API: Append incremental counter (-1, -2, etc.)
                    end
                end
            end
            
            %% File Persistence
            API->>API: Save raw files to directory and generate path/filenames
            
            %% Database Transaction Scope
            note over API, DB: Start Database Transaction
            
            API->>DB: INSERT INTO products (name_en, name_ar, description_en, description_ar, slug, price, current_stock, status...)
            DB-->>API: Return generated product_id
            
            API->>DB: INSERT INTO product_platforms (product_id, platform_id)
            API->>DB: INSERT INTO product_images (product_id, file_path, is_main)
            
            %% Audit Logging Step
            API->>DB: INSERT INTO action_logs (admin_id, action_type, entity_name, entity_id, new_value)
            
            DB-->>API: Transaction Commit Success
            note over API, DB: End Database Transaction
            
            %% Runtime URL Resolution
            API->>API: Resolve stored file_paths into complete absolute asset URLs
            
            API-->>App: 201 Created { product_id, slug, images: [ { url, is_main } ] }
            App-->>Admin: Display success message & return to product registry
        end
    end
```

## UC-010 - Browse Products by Category


### Step one - list categories

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant App as Client App (Mobile)
    participant API as Backend Server
    participant DB as Database

    Customer->>App: Opens Category Screen or Home Tab
    App->>API: GET /api/categories
    
    API->>DB: SELECT category_id, name_en, name_ar, description_en, description_ar FROM categories
    DB-->>API: Return category records
    
    API-->>App: 200 OK [ { category_id, name_en, name_ar, ... }, ... ]
    App->>App: Render category list / tabs in the UI
```

### step two - list products

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant App as Client App (Mobile)
    participant API as Backend Server
    participant DB as Database

    Customer->>App: Taps a category tab / button
    App->>API: GET /api/products?category_id={id}&page=1&limit=12&sort=newest
    
    %% Combined Database Query
    API->>DB: Query active products matching category_id (with sorting, limit, and offset)
    DB-->>API: Return matching rows (id, name_en, name_ar, price, cached average_rating, file_paths, current_stock)
    
    API->>DB: Count total active products matching category_id
    DB-->>API: Return total count integer (e.g., 0 or higher)
    
    alt No rows returned (Category empty or invalid ID)
        API-->>App: 200 OK { products: [], pagination: { total: 0, page: 1, limit: 12, total_pages: 0 } }
        App-->>Customer: Display "No products available in this category" placeholder
    else Products exist
        
        %% URL Resolution and Stock Conversion Logic
        API->>API: Resolve raw file_paths into full absolute asset URLs
        API->>API: Map current_stock numbers to client-friendly stock indicators
        
        API-->>App: 200 OK { products: [ { id, name_en, name_ar, price, average_rating, stock_status, images: [...] } ], pagination: { total, page, limit, total_pages } }
        
        App->>App: Build paginated product grid view
        App-->>Customer: Render product grid with details and star ratings
    end
```

## UC-018 - Search Products by Keyword & UC-019 -  Filter Products

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant App as Client App (Mobile)
    participant API as Backend Server
    participant DB as Database

    Customer->>App: Submits combinations of search keywords and/or sidebar filter criteria
    Note over App: Input criteria can mix: keyword, category_id, platform_id, price range, etc.
    
    App->>API: GET /api/products?search=...&category_id=...&platform_id=...&min_price=...&max_price=...&page=1&limit=12
    
    %% Query Construction Logic
    API->>API: Parse provided optional query parameters
    API->>API: Dynamically assemble base SQL string with conditional WHERE clauses
    
    %% Database Interaction
    API->>DB: Execute dynamic filtered query (with JOINs, ORDER BY, and LIMIT/OFFSET)
    DB-->>API: Return matched rows (id, name_en, name_ar, price, cached average_rating, file_paths, current_stock)
    
    API->>DB: Execute matching dynamic count query (ignoring LIMIT/OFFSET)
    DB-->>API: Return total matched count integer
    
    alt No products match the combined criteria
        API-->>App: 200 OK { products: [], pagination: { total: 0, page: 1, limit: 12, total_pages: 0 } }
        App-->>Customer: Display "No products match your filters" with a "Clear Filters" fallback
    else Products found
        
        %% Data Transformations
        API->>API: Resolve raw file_paths into full absolute asset URLs
        API->>API: Map current_stock numbers to standard stock status flags
        
        API-->>App: 200 OK { products: [ { id, name_en, name_ar, price, average_rating, stock_status, images: [...] } ], pagination: { total, page, limit, total_pages } }
        
        App->>App: Render paginated search/filter result grid
        App-->>Customer: Show matching products while preserving applied filter checkboxes
    end
```
