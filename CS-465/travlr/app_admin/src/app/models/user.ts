// The Angular side only needs the user's email and name.
// The password hash and salt stay on the server.
export class User {
    email: string;
    name: string;

    constructor()
    {
        this.email = '';
        this.name = '';
    }
}
