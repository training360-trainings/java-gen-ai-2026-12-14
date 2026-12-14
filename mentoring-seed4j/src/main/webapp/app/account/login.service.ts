import axios, { type AxiosResponse } from 'axios';

export default class LoginService {
  async logout(): Promise<AxiosResponse<any>> {
    return axios.post('api/logout');
  }
}
