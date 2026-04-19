import { useContext } from 'react';
import { UserCreditContext } from '../context/UserCreditContext';

export const useUserCredit = () => {
  const context = useContext(UserCreditContext);
  if (!context) {
    throw new Error('useUserCredit must be used within a UserCreditProvider');
  }
  return context;
};
