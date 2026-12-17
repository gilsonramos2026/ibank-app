export const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/;

export interface RegisterFormState {
  fullName: string;
  email: string;
  phone: string;
  password: string;
  confirm: string;
}

export function getPasswordError(password: string): string | undefined {
  if (!password) return undefined;
  return PASSWORD_RULE.test(password) ? undefined : 'Mínimo 8 caracteres, com letras e números.';
}

export function getConfirmError(password: string, confirm: string): string | undefined {
  if (!confirm) return undefined;
  return confirm === password ? undefined : 'As senhas não conferem.';
}

export function isRegisterValid(form: RegisterFormState): boolean {
  return Boolean(
    form.fullName.trim() &&
      form.email &&
      PASSWORD_RULE.test(form.password) &&
      form.password === form.confirm,
  );
}