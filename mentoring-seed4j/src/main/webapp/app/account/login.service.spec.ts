import { beforeEach, describe, expect, it, vi } from 'vitest';

import axios from 'axios';

import LoginService from './login.service';

const axiosStub = {
  get: vi.spyOn(axios, 'get'),
  post: vi.spyOn(axios, 'post'),
};

describe('Login Service test suite', () => {
  let loginService: LoginService;

  beforeEach(() => {
    loginService = new LoginService({ emit: vi.fn() });
  });

  it('should call global logout when asked to', () => {
    axiosStub.post.mockResolvedValue({});

    loginService.logout();

    expect(axiosStub.post).toHaveBeenCalledWith('api/logout');
  });
});
