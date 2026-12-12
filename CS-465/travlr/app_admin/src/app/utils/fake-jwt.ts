// Builds an unsigned JWT-shaped string for tests. Only the payload matters to
// the Angular side; the server is what checks the signature.
export function fakeJwt(payload: object): string {
  const b64url = (o: object) =>
    btoa(JSON.stringify(o)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
  return b64url({ alg: 'HS256', typ: 'JWT' }) + '.' + b64url(payload) + '.signature';
}

export const inOneHour = () => Math.floor(Date.now() / 1000) + 3600;
export const oneMinuteAgo = () => Math.floor(Date.now() / 1000) - 60;
