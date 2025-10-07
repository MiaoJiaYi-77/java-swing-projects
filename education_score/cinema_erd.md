```mermaid
erDiagram
    USER ||--o{ ORDER : places
    USER ||--o{ TICKET : "holds"
    USER ||--o{ COMMENT : writes
    USER ||--o{ FAVORITE : has
    USER ||--o{ BILL : "generates"
    
    ADMIN ||--o{ CINEMA : manages
    
    CINEMA ||--o{ HALL : contains
    
    MOVIE ||--o{ SCHEDULE : "has screenings"
    MOVIE ||--o{ COMMENT : "has reviews"
    MOVIE ||--o{ FAVORITE : "is favorited"
    
    HALL ||--o{ SCHEDULE : hosts
    
    SCHEDULE ||--o{ TICKET : "sells seats"
    
    ORDER ||--o{ TICKET : contains
    ORDER ||--|{ BILL : "results in"
    
    USER {
        int id PK
        varchar50 username
        varchar50 password
        varchar50 nickname
        varchar20 phone
        varchar100 email
        enum role
        boolean is_vip
        datetime vip_expire_at
        datetime created_at
        datetime updated_at
    }
    
    ADMIN {
        int id PK
        varchar50 username
        varchar50 password
        varchar50 name
        varchar20 phone
        enum role
        datetime created_at
    }
    
    CINEMA {
        int id PK
        varchar100 name
        varchar200 address
        int admin_id FK
        datetime created_at
        datetime updated_at
    }
    
    HALL {
        int id PK
        varchar50 name
        int cinema_id FK
        text seat_map
        datetime created_at
        datetime updated_at
    }
    
    MOVIE {
        int id PK
        varchar100 name
        varchar50 type
        text description
        int duration
        varchar50 director
        varchar200 actors
        date release_date
        boolean is_advance
        varchar200 poster_url
        datetime created_at
        datetime updated_at
    }
    
    SCHEDULE {
        int id PK
        int movie_id FK
        int hall_id FK
        datetime start_time
        datetime end_time
        decimal price
        boolean is_advance
        datetime created_at
        datetime updated_at
    }
    
    ORDER {
        int id PK
        int user_id FK
        decimal total_amount
        enum status
        datetime created_at
        datetime updated_at
    }
``` 