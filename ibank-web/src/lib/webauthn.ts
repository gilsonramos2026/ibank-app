
/** Helpers da Web Authentication API (impressao digital / Face ID / Windows Hello). */

import type { AssertionOptions, AssertionPayload, RegistrationOptions } from "../types";

export function toBase64Url(data: ArrayBuffer | Uint8Array): string {
  const bytes = data instanceof Uint8Array ? data : new Uint8Array(data);
  let bin = '';
  for (const b of bytes) bin += String.fromCharCode(b);
  return btoa(bin).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

export function fromBase64Url(value: string): Uint8Array<ArrayBuffer> {
  const b64 = value.replace(/-/g, '+').replace(/_/g, '/').padEnd(Math.ceil(value.length / 4) * 4, '=');
  const bin = atob(b64);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}

/** O navegador expoe a API? (precisa de HTTPS ou localhost). */
export function biometricsSupported(): boolean {
  return typeof window !== 'undefined' && !!window.PublicKeyCredential && !!navigator.credentials;
}

/** Existe um autenticador de plataforma (sensor de digital/Face ID/Windows Hello) neste aparelho? */
export async function platformAuthenticatorAvailable(): Promise<boolean> {
  if (!biometricsSupported()) return false;
  try {
    return await PublicKeyCredential.isUserVerifyingPlatformAuthenticatorAvailable();
  } catch {
    return false;
  }
}

/** navigator.credentials.create(): cria a chave no aparelho (pede a digital). */
export async function createFingerprint(o: RegistrationOptions) {
  const cred = (await navigator.credentials.create({
    publicKey: {
      challenge: fromBase64Url(o.challenge),
      rp: { id: o.rpId, name: o.rpName },
      user: { id: fromBase64Url(o.userHandle), name: o.userName, displayName: o.userDisplayName },
      pubKeyCredParams: [
        { type: 'public-key', alg: -7 }, // ES256
        { type: 'public-key', alg: -257 }, // RS256
      ],
      authenticatorSelection: { authenticatorAttachment: 'platform', userVerification: 'required', residentKey: 'preferred' },
      excludeCredentials: o.excludeCredentialIds.map((id) => ({ type: 'public-key' as const, id: fromBase64Url(id) })),
      timeout: o.timeoutMs,
      attestation: 'none',
    },
  })) as PublicKeyCredential | null;
  if (!cred) throw new Error('Nenhuma credencial foi criada.');
  const r = cred.response as AuthenticatorAttestationResponse;
  return { clientDataJSON: toBase64Url(r.clientDataJSON), attestationObject: toBase64Url(r.attestationObject) };
}

/** navigator.credentials.get(): assina o desafio com a chave do aparelho (pede a digital). */
export async function getFingerprintAssertion(o: AssertionOptions): Promise<AssertionPayload> {
  const cred = (await navigator.credentials.get({
    publicKey: {
      challenge: fromBase64Url(o.challenge),
      rpId: o.rpId,
      allowCredentials: o.allowCredentialIds.map((id) => ({ type: 'public-key' as const, id: fromBase64Url(id) })),
      userVerification: 'required',
      timeout: o.timeoutMs,
    },
  })) as PublicKeyCredential | null;
  if (!cred) throw new Error('Nenhuma digital foi lida.');
  const r = cred.response as AuthenticatorAssertionResponse;
  return {
    credentialId: toBase64Url(cred.rawId),
    clientDataJSON: toBase64Url(r.clientDataJSON),
    authenticatorData: toBase64Url(r.authenticatorData),
    signature: toBase64Url(r.signature),
  };
}

/** Traduz os erros do navegador (DOMException) em mensagens para o usuario. */
export function biometricErrorMessage(e: unknown): string | null {
  const name = (e as { name?: string } | null)?.name;
  switch (name) {
    case 'NotAllowedError':
      return 'A leitura da digital foi cancelada ou demorou demais. Tente novamente.';
    case 'InvalidStateError':
      return 'Este aparelho já está cadastrado.';
    case 'NotSupportedError':
    case 'SecurityError':
      return 'Este navegador/endereço não permite usar a impressão digital (use HTTPS ou localhost).';
    case 'AbortError':
      return 'Operação cancelada.';
    default:
      return null; // erro da API: o chamador usa errorMessage()
  }
}
