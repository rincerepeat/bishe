import axios from "axios";

const API_BASE_URL = "/api";

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  withCredentials: true,
  headers: {
    "Content-Type": "application/json",
  },
});

export const contentApi = {
  /** multipart 上传到后端，再由后端写入阿里云 OSS */
  uploadFiles: (files: File[]) => {
    const form = new FormData();
    for (const f of files) {
      form.append("files", f);
    }
    return axios.post(`${API_BASE_URL}/content/upload`, form, {
      timeout: 120000,
      withCredentials: true,
    });
  },
  generateContent: (data: {
    fileIds: string[];
    contentType: string;
    editStyle: string;
    enableSceneAnnotation: boolean;
  }) => {
    return api.post("/content/generate", data);
  },
  getRecommendedContent: (params: {
    category?: string;
    sort?: string;
    page?: number;
    limit?: number;
  }) => {
    return api.get("/content/recommend", { params });
  },
  likeContent: (id: string) => {
    return api.post(`/content/like/${id}`);
  },
  unlikeContent: (id: string) => {
    return api.post(`/content/unlike/${id}`);
  },
  addComment: (id: string, content: string) => {
    return api.post(`/content/comment/${id}`, { content });
  },
  getPendingContent: (params: { page?: number; limit?: number }) => {
    return api.get("/content/pending", { params });
  },
  /** 管理端：按审核状态拉取内容，status: all | pending | approved | rejected */
  getModerationList: (params: {
    status?: string;
    page?: number;
    limit?: number;
  }) => {
    return api.get("/content/moderation", { params });
  },
  approveContent: (id: string) => {
    return api.put(`/content/approve/${id}`);
  },
  rejectContent: (id: string) => {
    return api.put(`/content/reject/${id}`);
  },
};

export const serviceApi = {
  getRecommendedServices: (params: {
    page?: number;
    limit?: number;
    /** 与内容消费页筛选/点赞偏好一致：image | video */
    preferredType?: string;
  }) => {
    return api.get("/services/recommend", { params });
  },
  bookService: (
    id: string,
    data: {
      date: string;
      time: string;
      people: number;
    },
  ) => {
    return api.post(`/services/book/${id}`, data);
  },
  getMerchants: (params: { page?: number; limit?: number }) => {
    return api.get("/merchants", { params });
  },
  contactMerchant: (
    id: string,
    data: {
      message: string;
    },
  ) => {
    return api.post(`/merchants/contact/${id}`, data);
  },
};

export const userApi = {
  getUsers: (params: { search?: string; page?: number; limit?: number }) => {
    return api.get("/users", { params });
  },
  updateUserStatus: (id: string, status: string) => {
    return api.put(`/users/status/${id}`, { status });
  },
  login: (data: { username: string; password: string }) => {
    return api.post("/auth/login", data);
  },
  register: (data: { username: string; password: string; email: string }) => {
    return api.post("/auth/register", data);
  },
  getCurrentUser: () => {
    return api.get("/auth/me");
  },
  logout: () => {
    return api.post("/auth/logout");
  },
};

export default api;
