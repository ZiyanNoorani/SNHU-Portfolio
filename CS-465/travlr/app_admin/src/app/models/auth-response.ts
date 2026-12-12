// Shape of the reply from /api/login and /api/register
export class AuthResponse {
    token: string;

    constructor()
    {
        this.token = '';
    }
}
