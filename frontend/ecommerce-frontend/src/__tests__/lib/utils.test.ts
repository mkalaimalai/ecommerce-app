import { formatCurrency, formatDate, formatDateTime, classNames, generateId } from '@/lib/utils';

describe('utils', () => {
  describe('formatCurrency', () => {
    it('should format a whole number as USD', () => {
      expect(formatCurrency(10)).toBe('$10.00');
    });

    it('should format a decimal number as USD', () => {
      expect(formatCurrency(99.99)).toBe('$99.99');
    });

    it('should format zero', () => {
      expect(formatCurrency(0)).toBe('$0.00');
    });

    it('should format large numbers with comma separators', () => {
      expect(formatCurrency(1234.56)).toBe('$1,234.56');
    });
  });

  describe('formatDate', () => {
    it('should format ISO date string to readable format', () => {
      const result = formatDate('2024-01-15T10:30:00Z');
      expect(result).toContain('January');
      expect(result).toContain('15');
      expect(result).toContain('2024');
    });
  });

  describe('formatDateTime', () => {
    it('should include both date and time', () => {
      const result = formatDateTime('2024-06-15T14:30:00Z');
      expect(result).toContain('Jun');
      expect(result).toContain('15');
      expect(result).toContain('2024');
    });
  });

  describe('classNames', () => {
    it('should join class names', () => {
      expect(classNames('foo', 'bar')).toBe('foo bar');
    });

    it('should filter falsy values', () => {
      expect(classNames('foo', false, undefined, 'bar')).toBe('foo bar');
    });

    it('should return empty string for no truthy values', () => {
      expect(classNames(false, undefined)).toBe('');
    });
  });

  describe('generateId', () => {
    it('should return a UUID string', () => {
      const id = generateId();
      expect(id).toMatch(/^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i);
    });

    it('should return unique values', () => {
      const id1 = generateId();
      const id2 = generateId();
      expect(id1).not.toBe(id2);
    });
  });
});
