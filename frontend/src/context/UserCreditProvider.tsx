
import { useAuth } from '@clerk/react';
import axios from 'axios';
import {
  useCallback,
  useEffect,
  useState,
  type ReactNode,
  type SetStateAction,
} from 'react';
import toast from 'react-hot-toast';
import apiEndpoints from '../util/apiEndpoint';
import { UserCreditContext } from './UserCreditContext';



export const UserCreditProvider = ({ children }: { children: ReactNode }) => {
  const [credits, setCredits] = useState(5);
  const [loading, setLoading] = useState(false);
  const { getToken, isLoaded, isSignedIn } = useAuth();

  
  //Function to fetch user credits from backend
  const fetchUserCredits = useCallback(async () => {
    if (!isLoaded || !isSignedIn) return;

    setLoading(true);
    try {
      const token = await getToken();
      if (!token) return;

      const response = await axios.get(apiEndpoints.GET_CREDITS , {
        headers: { Authorization: `Bearer ${token}` },
      });
      if (response.status === 200) {
        setCredits(response.data.credits);
      } else {
        toast.error('Unable to get the credits');
      }
    } catch (error) {
      console.error('Failed to fetch user credits:', error);
    } finally {
      setLoading(false);
    }
  }, [getToken, isLoaded, isSignedIn]);

  useEffect(() => {
    if (isLoaded && isSignedIn) {
      fetchUserCredits();
    }
  }, [fetchUserCredits, isLoaded, isSignedIn]);

  const updateCredits = useCallback((newCredits: SetStateAction<number>) => {
    setCredits(newCredits);
  }, []);

  const contextValue = {
    credits,
    setCredits,
    fetchUserCredits,
    updateCredits,
    loading
  };

 
  return (
    <UserCreditContext.Provider value={contextValue}>
      {children}
    </UserCreditContext.Provider>
  );
};
