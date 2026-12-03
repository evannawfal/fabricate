# syntax=docker/dockerfile:1

# Debian, not Alpine: onnxruntime-node (used for background removal) needs glibc.
FROM node:24-slim
WORKDIR /app

COPY package.json package-lock.json ./
# onnxruntime-node would also download its CUDA build, which GitHub no longer serves; the CPU build is enough.
RUN npm ci --onnxruntime-node-install-cuda=skip

COPY . .

# sets process.env.PORT
ENV PORT=3000 
ENV NODE_ENV=development

# documents that the container listens on port 3000
EXPOSE 3000

CMD ["npm", "run", "dev"]
