import { createContext, type Dispatch, type SetStateAction } from 'react';

export type UserCreditContextValue = {
  credits: number;
  setCredits: Dispatch<SetStateAction<number>>;
  fetchUserCredits: () => Promise<void>;
  updateCredits: (newCredits: SetStateAction<number>) => void;
  loading: boolean;
};

export const UserCreditContext = createContext<UserCreditContextValue | null>(
  null,
);
