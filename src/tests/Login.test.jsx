import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import LoginPage from '../pages/LoginPage';
import { BrowserRouter } from 'react-router-dom';
import { vi, describe, it, expect, beforeEach } from 'vitest';
import api from '../api';

vi.mock('../api', () => ({
  default: { post: vi.fn(), get: vi.fn() },
}));

const mockLogin = vi.fn();
const mockShowAlert = vi.fn();
const mockNavigate = vi.fn();

vi.mock('../context/AuthContext', () => ({
  useAuth: () => ({ login: mockLogin })
}));

vi.mock('../context/AlertContext', () => ({
  useAlert: () => ({ showAlert: mockShowAlert })
}));

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

vi.mock('../components/PageTransition', () => ({
  default: ({ children }) => <div>{children}</div>
}));

describe('Login Stranica - Napredni Testovi (JWT)', () => {

  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('prikazuje grešku za prazna polja (Validation)', async () => {
    render(<BrowserRouter><LoginPage /></BrowserRouter>);

    const submitBtn = screen.getByRole('button', { name: /Prijavi se/i });
    fireEvent.click(submitBtn);

    await waitFor(() => {
      expect(screen.getByText(/Korisničko ime je obavezno/i)).toBeInTheDocument();
      expect(screen.getByText(/Lozinka je obavezna/i)).toBeInTheDocument();
    });
  });

  it('uspešno loguje korisnika i čuva JWT token', async () => {
    const mockUser = { id: 1, username: 'pera', role: 'user', ime: 'Pera' };
    api.post.mockResolvedValueOnce({ data: { token: 'jwt-token-123', user: mockUser } });

    render(<BrowserRouter><LoginPage /></BrowserRouter>);

    fireEvent.change(screen.getByLabelText(/Korisničko ime/i), { target: { value: 'pera' } });
    fireEvent.change(screen.getByLabelText(/Lozinka/i), { target: { value: 'sifra123' } });

    fireEvent.click(screen.getByRole('button', { name: /Prijavi se/i }));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/auth/login', { username: 'pera', password: 'sifra123' });
      expect(mockLogin).toHaveBeenCalledWith(mockUser, 'jwt-token-123');
      expect(mockNavigate).toHaveBeenCalledWith('/ponuda');
      expect(mockShowAlert).toHaveBeenCalledWith(expect.stringMatching(/dobrodošli/i), expect.anything());
    });
  });

  it('prikazuje grešku za pogrešnu lozinku (401)', async () => {
    api.post.mockRejectedValueOnce({ response: { status: 401 } });

    render(<BrowserRouter><LoginPage /></BrowserRouter>);

    fireEvent.change(screen.getByLabelText(/Korisničko ime/i), { target: { value: 'nepoznat' } });
    fireEvent.change(screen.getByLabelText(/Lozinka/i), { target: { value: 'greska' } });

    fireEvent.click(screen.getByRole('button', { name: /Prijavi se/i }));

    await waitFor(() => {
      expect(mockShowAlert).toHaveBeenCalledWith(expect.stringMatching(/pogrešno/i), expect.anything());
    });
  });

  it('uspešno registruje novog korisnika', async () => {
    api.post.mockResolvedValueOnce({ status: 201, data: { id: 123 } });

    render(<BrowserRouter><LoginPage /></BrowserRouter>);

    fireEvent.click(screen.getByText('Registruj se'));

    fireEvent.change(screen.getByLabelText('Ime'), { target: { value: 'Marko' } });
    fireEvent.change(screen.getByLabelText('Prezime'), { target: { value: 'Markovic' } });
    fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'marko@example.com' } });
    fireEvent.change(screen.getByLabelText('Korisničko ime'), { target: { value: 'marko123' } });
    fireEvent.change(screen.getByLabelText('Lozinka'), { target: { value: 'tajna123' } });

    fireEvent.click(screen.getByRole('button', { name: /Registruj se/i }));

    await waitFor(() => {
      expect(api.post).toHaveBeenCalledWith('/auth/register', expect.objectContaining({
        username: 'marko123',
        email: 'marko@example.com',
      }));
      expect(mockShowAlert).toHaveBeenCalledWith(expect.stringMatching(/uspe/i), expect.anything());
    });
  });
});
