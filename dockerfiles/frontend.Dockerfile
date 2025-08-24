# Multi-stage build để tối ưu kích thước image
FROM node:18-alpine AS builder

# Set working directory
WORKDIR /app

# Copy package files
COPY Project_DA/package*.json ./

# Install dependencies
RUN npm install

# Copy source code
COPY Project_DA/ .

# Build the application without TypeScript check
RUN npm run build -- --mode production

# Production stage
FROM nginx:alpine

# Install curl for health check
RUN apk add --no-cache curl

# Copy custom nginx config
COPY dockerfiles/nginx.conf /etc/nginx/nginx.conf

# Copy built files from builder stage
COPY --from=builder /app/dist /usr/share/nginx/html

# Create necessary directories
RUN mkdir -p /var/cache/nginx /var/log/nginx /run

# Expose port
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:80/ || exit 1

# Start nginx
CMD ["nginx", "-g", "daemon off;"]