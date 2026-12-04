using System.Security.Cryptography;

namespace Board.Api.Support;

/// <summary>PBKDF2(SHA-256) 비밀번호 해시. 저장 형식: salt(hex):hash(hex).</summary>
public static class PasswordHasher
{
    private const int SaltSize = 16;
    private const int HashSize = 32;
    private const int Iterations = 10000;

    public static string Hash(string password)
    {
        byte[] salt = RandomNumberGenerator.GetBytes(SaltSize);
        byte[] hash = Rfc2898DeriveBytes.Pbkdf2(password, salt, Iterations, HashAlgorithmName.SHA256, HashSize);
        return Convert.ToHexString(salt) + ":" + Convert.ToHexString(hash);
    }

    public static bool Verify(string password, string stored)
    {
        int separator = stored.IndexOf(':');
        if (separator <= 0)
        {
            return false;
        }
        byte[] salt = Convert.FromHexString(stored.Substring(0, separator));
        byte[] expected = Convert.FromHexString(stored.Substring(separator + 1));
        byte[] actual = Rfc2898DeriveBytes.Pbkdf2(password, salt, Iterations, HashAlgorithmName.SHA256, HashSize);
        return CryptographicOperations.FixedTimeEquals(actual, expected);
    }
}
