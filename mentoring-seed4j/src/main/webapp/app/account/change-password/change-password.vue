<template>
  <div>
    <div class="d-flex justify-content-center">
      <div class="col-md-8">
        <h2 v-if="username" id="password-title">
          <span
            >Password for [<strong>{{ username }}</strong
            >]</span
          >
        </h2>

        <div class="alert alert-success" role="alert" v-if="success"><strong>Password changed!</strong></div>
        <div class="alert alert-danger" role="alert" v-if="error">
          <strong>An error has occurred!</strong> The password could not be changed.
        </div>

        <div class="alert alert-danger" role="alert" v-if="doNotMatch">The password and its confirmation do not match!</div>

        <form name="form" id="password-form" @submit.prevent="changePassword()">
          <div class="mb-3">
            <label class="form-control-label" for="currentPassword">Current password</label>
            <input
              type="password"
              class="form-control"
              id="currentPassword"
              name="currentPassword"
              :class="{ 'is-valid': !v$.resetPassword.currentPassword.$invalid, 'is-invalid': v$.resetPassword.currentPassword.$invalid }"
              placeholder="Current password"
              v-model="v$.resetPassword.currentPassword.$model"
              required
              data-cy="currentPassword"
            />
            <div v-if="v$.resetPassword.currentPassword.$anyDirty && v$.resetPassword.currentPassword.$invalid">
              <small class="form-text text-danger" v-if="v$.resetPassword.currentPassword.required.$invalid"
                >Your password is required.</small
              >
            </div>
          </div>
          <div class="mb-3">
            <label class="form-control-label" for="newPassword">New password</label>
            <input
              type="password"
              class="form-control"
              id="newPassword"
              name="newPassword"
              placeholder="New password"
              :class="{ 'is-valid': !v$.resetPassword.newPassword.$invalid, 'is-invalid': v$.resetPassword.newPassword.$invalid }"
              v-model="v$.resetPassword.newPassword.$model"
              minlength="4"
              maxlength="50"
              required
              data-cy="newPassword"
            />
            <div v-if="v$.resetPassword.newPassword.$anyDirty && v$.resetPassword.newPassword.$invalid">
              <small class="form-text text-danger" v-if="v$.resetPassword.newPassword.required.$invalid">Your password is required.</small>
              <small class="form-text text-danger" v-if="v$.resetPassword.newPassword.minLength.$invalid"
                >Your password is required to be at least 4 characters.</small
              >
              <small class="form-text text-danger" v-if="v$.resetPassword.newPassword.maxLength.$invalid"
                >Your password cannot be longer than 50 characters.</small
              >
            </div>
          </div>
          <div class="mb-3">
            <label class="form-control-label" for="confirmPassword">New password confirmation</label>
            <input
              type="password"
              class="form-control"
              id="confirmPassword"
              name="confirmPassword"
              :class="{ 'is-valid': !v$.resetPassword.confirmPassword.$invalid, 'is-invalid': v$.resetPassword.confirmPassword.$invalid }"
              placeholder="Confirm the new password"
              v-model="v$.resetPassword.confirmPassword.$model"
              minlength="4"
              maxlength="50"
              required
              data-cy="confirmPassword"
            />
            <div v-if="v$.resetPassword.confirmPassword.$anyDirty && v$.resetPassword.confirmPassword.$invalid">
              <small class="form-text text-danger" v-if="v$.resetPassword.confirmPassword.sameAsPassword.$invalid"
                >The password and its confirmation do not match!</small
              >
            </div>
          </div>

          <button type="submit" :disabled="v$.resetPassword.$invalid" class="btn btn-primary" data-cy="submit">Save</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script lang="ts" src="./change-password.component.ts"></script>
