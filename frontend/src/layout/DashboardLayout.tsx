import { TooltipProvider } from '@/components/ui/tooltip';
import { useUser } from '@clerk/react'
import React, {  type ReactNode } from 'react'

const DashboardLayout = ({children}:{children:ReactNode}) => {
  const {user} = useUser();
  return (
  
  );
}

export default DashboardLayout;


// return (
//   <>
//   <div>
//     {/* Navbar component goes here */}
//     navbar 
//     {user && (
//       <div className="flex">
//         <div className="max-[1080px]:hidden">
//           {/* Sidebar component goes here */}
//           sidemenu 
//         </div>
//         <div className="grow max-5">{children}</div>
//       </div>
//     )}
//   </div>
//   </>
// )