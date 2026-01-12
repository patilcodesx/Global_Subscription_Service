\# 📦 Shopcardd Global Subscription Service



A centralized subscription \& billing service for managing tenants, plans, and API-based authentication across Shopcardd products.





\### 🔑 Environment Variables

| Key | Description | Example |

| :--- | :--- | :--- |

| DB\_URL | Database connection string | jdbc:mysql://localhost:3306/shopcardd |

| DB\_USERNAME | Database username | root |

| DB\_PASSWORD | Database password | password |

| API\_KEY\_HEADER | API key header name | Bearer X-API-KEY |



\### 🗺 API Endpoints

| Method | Endpoint | Description | Auth? |

| :--- | :--- | :--- | :--- |

| POST | /api/v1/projects | Create new project | No |

| PUT | /api/v1/projects/update | Update project name, company name, email, password | Yes |

| POST | /api/v1/api-keys/rotate | Rotate API key | Yes |

| GET | /api/v1/test | Test / health check API | No |



\### 👥 Maintainers

\- Lead: Danish Ansari  

\- Developers: Varun Agrawal, Deepak Jaiswal



